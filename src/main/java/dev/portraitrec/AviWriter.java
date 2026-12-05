package dev.portraitrec;

import java.io.Closeable;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/** Escritor mínimo de AVI con video MJPEG (sin librerías externas). */
public class AviWriter implements Closeable {
    private final RandomAccessFile f;
    private final int w, h, fps;
    private final List<int[]> index = new ArrayList<>(); // {offset, size}
    private int frames = 0;
    private long maxFrame = 0;
    private static final int MOVI_FOURCC_POS = 220;

    public AviWriter(java.io.File file, int w, int h, int fps) throws IOException {
        this.f = new RandomAccessFile(file, "rw");
        this.w = w; this.h = h; this.fps = fps;
        f.setLength(0);
        f.write(header(0, 0));
    }

    private byte[] header(int totalFrames, long moviBytes) {
        ByteBuffer b = ByteBuffer.allocate(224).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(0).put("AVI ".getBytes());
        b.put("LIST".getBytes()).putInt(192).put("hdrl".getBytes());
        b.put("avih".getBytes()).putInt(56);
        b.putInt(1_000_000 / fps).putInt(0).putInt(0).putInt(0x10)
         .putInt(totalFrames).putInt(0).putInt(1).putInt((int) maxFrame)
         .putInt(w).putInt(h).putInt(0).putInt(0).putInt(0).putInt(0);
        b.put("LIST".getBytes()).putInt(116).put("strl".getBytes());
        b.put("strh".getBytes()).putInt(56);
        b.put("vids".getBytes()).put("MJPG".getBytes()).putInt(0).putInt(0).putInt(0)
         .putInt(1).putInt(fps).putInt(0).putInt(totalFrames).putInt((int) maxFrame)
         .putInt(-1).putInt(0).putShort((short) 0).putShort((short) 0)
         .putShort((short) w).putShort((short) h);
        b.put("strf".getBytes()).putInt(40);
        b.putInt(40).putInt(w).putInt(h).putShort((short) 1).putShort((short) 24)
         .put("MJPG".getBytes()).putInt(w * h * 3).putInt(0).putInt(0).putInt(0).putInt(0);
        b.put("LIST".getBytes()).putInt((int) (4 + moviBytes)).put("movi".getBytes());
        return b.array();
    }

    public void writeFrame(byte[] jpg) throws IOException {
        long pos = f.getFilePointer();
        ByteBuffer h8 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        h8.put("00dc".getBytes()).putInt(jpg.length);
        f.write(h8.array());
        f.write(jpg);
        if ((jpg.length & 1) == 1) f.write(0);
        index.add(new int[]{(int) (pos - MOVI_FOURCC_POS), jpg.length});
        maxFrame = Math.max(maxFrame, jpg.length);
        frames++;
    }

    @Override
    public void close() throws IOException {
        long moviEnd = f.getFilePointer();
        long moviBytes = moviEnd - 224 + 0; // solo los chunks
        ByteBuffer idx = ByteBuffer.allocate(8 + index.size() * 16).order(ByteOrder.LITTLE_ENDIAN);
        idx.put("idx1".getBytes()).putInt(index.size() * 16);
        for (int[] e : index) idx.put("00dc".getBytes()).putInt(0x10).putInt(e[0]).putInt(e[1]);
        f.write(idx.array());
        long len = f.getFilePointer();
        byte[] hdr = header(frames, moviBytes);
        ByteBuffer.wrap(hdr).order(ByteOrder.LITTLE_ENDIAN).putInt(4, (int) (len - 8));
        f.seek(0);
        f.write(hdr);
        f.close();
    }
}
