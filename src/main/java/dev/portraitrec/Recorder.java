package dev.portraitrec;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import org.lwjgl.stb.STBIWriteCallback;
import org.lwjgl.stb.STBImageWrite;
import org.lwjgl.system.MemoryUtil;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Recorder {
    // ===== AJUSTES =====
    static final int OUT_W = 720;        // 4:5 -> 720x900
    static final int OUT_H = 900;
    static final int FPS = 30;           // bájalo a 20 si te baja mucho los FPS
    static final int JPEG_QUALITY = 85;
    // true  = estira todo el frame a 4:5 (se ve TODO el HUD, tipo "stretched")
    // false = recorta el centro a 4:5 (sin deformar, pero pierdes los lados)
    static final boolean STRETCH = true;
    // ===================

    private record Frame(NativeImage img, long nanos) {}
    private static final Frame STOP = new Frame(null, 0);

    private static volatile boolean recording = false;
    private static BlockingQueue<Frame> queue;
    private static long startNanos, lastCapture;

    public static void toggle() {
        if (recording) stop(); else start();
    }

    private static void start() {
        MinecraftClient mc = MinecraftClient.getInstance();
        File dir = new File(mc.runDirectory, "recordings");
        dir.mkdirs();
        File out = new File(dir, "rec-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date()) + ".avi");
        queue = new ArrayBlockingQueue<>(4);
        startNanos = System.nanoTime();
        lastCapture = 0;
        recording = true;
        Thread t = new Thread(() -> worker(out, queue), "PortraitRec-Writer");
        t.setDaemon(true);
        t.start();
        msg("Grabando... (F8 para parar)");
    }

    private static void stop() {
        recording = false;
        try { queue.put(STOP); } catch (InterruptedException ignored) {}
        msg("Guardado en la carpeta recordings");
    }

    private static void msg(String s) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.sendMessage(Text.literal("[PortraitRec] " + s), true);
    }

    /** Se llama en el hilo de render al final de cada frame. */
    public static void onFrameEnd() {
        if (!recording) return;
        long now = System.nanoTime();
        if (now - lastCapture < 1_000_000_000L / FPS) return;
        lastCapture = now;
        try {
            NativeImage img = ScreenshotRecorder.takeScreenshot(MinecraftClient.getInstance().getFramebuffer());
            if (!queue.offer(new Frame(img, now - startNanos))) img.close(); // cola llena: suelta el frame
        } catch (Throwable t) {
            recording = false;
            t.printStackTrace();
            msg("Error al capturar, mira el log");
        }
    }

    private static void worker(File out, BlockingQueue<Frame> q) {
        try (AviWriter avi = new AviWriter(out, OUT_W, OUT_H, FPS)) {
            byte[] last = null;
            long written = 0;
            while (true) {
                Frame f = q.take();
                if (f == STOP) break;
                byte[] jpg;
                try { jpg = jpeg(convert(f.img)); } finally { f.img.close(); }
                long target = (f.nanos * FPS) / 1_000_000_000L; // índice de frame que toca
                // si se soltaron frames, repite el anterior para no acelerar el video
                while (last != null && written < target) { avi.writeFrame(last); written++; }
                avi.writeFrame(jpg); written++;
                last = jpg;
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    /** Pasa NativeImage -> int[] ARGB de OUT_W x OUT_H (muestreo simple, rápido). */
    private static int[] convert(NativeImage src) {
        int sw = src.getWidth(), sh = src.getHeight();
        int cx = 0, cy = 0, cw = sw, ch = sh;
        if (!STRETCH) {
            double want = (double) OUT_W / OUT_H;
            if ((double) sw / sh > want) { cw = (int) (sh * want); cx = (sw - cw) / 2; }
            else { ch = (int) (sw / want); cy = (sh - ch) / 2; }
        }
        int[] px = new int[OUT_W * OUT_H];
        for (int y = 0; y < OUT_H; y++) {
            int sy = cy + (int) ((long) y * ch / OUT_H);
            for (int x = 0; x < OUT_W; x++) {
                int sx = cx + (int) ((long) x * cw / OUT_W);
                px[y * OUT_W + x] = src.getColorArgb(sx, sy);
            }
        }
        return px;
    }

    /** JPEG con stb (viene incluido en Minecraft, no usa AWT). */
    private static byte[] jpeg(int[] argb) {
        ByteBuffer buf = MemoryUtil.memAlloc(OUT_W * OUT_H * 4);
        for (int p : argb) buf.put((byte) (p >> 16)).put((byte) (p >> 8)).put((byte) p).put((byte) 255);
        buf.flip();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        STBIWriteCallback cb = STBIWriteCallback.create((ctx, data, size) -> {
            byte[] b = new byte[size];
            MemoryUtil.memByteBuffer(data, size).get(b);
            out.write(b, 0, size);
        });
        try {
            STBImageWrite.stbi_write_jpg_to_func(cb, 0L, OUT_W, OUT_H, 4, buf, JPEG_QUALITY);
        } finally {
            cb.free();
            MemoryUtil.memFree(buf);
        }
        return out.toByteArray();
    }
}
