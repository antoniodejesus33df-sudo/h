package com.omnimod.client;

/** Datos extra que se pegan al estado de render del jugador (vía mixin). */
public interface OmniStateAccess {
    int omni$getId();
    void omni$setId(int id);
    float[] omni$phys();
}
