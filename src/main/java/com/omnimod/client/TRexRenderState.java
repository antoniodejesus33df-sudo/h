package com.omnimod.client;

import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;

public class TRexRenderState extends LivingEntityRenderState {
    public float attackProgress;
    public final ItemRenderState heldItem = new ItemRenderState();
}
