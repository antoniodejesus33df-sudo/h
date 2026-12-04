package com.omnimod.client;

import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;

public class TRexRenderState extends LivingEntityRenderState {
    public float attackProgress;
    /** Hay un item (espada) en la boca: el golpe es de lado, no de arriba a abajo. */
    public boolean holdingItem;
    public final ItemRenderState heldItem = new ItemRenderState();
}
