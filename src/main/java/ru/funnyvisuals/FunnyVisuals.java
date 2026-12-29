package ru.funnyvisuals;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import ru.funnyvisuals.client.VisualClientEvents;

@Mod(FunnyVisuals.MOD_ID)
public final class FunnyVisuals {
    public static final String MOD_ID = "funnyvisuals";

    public FunnyVisuals() {
        // Register HUD and tick handlers on NeoForge's gameplay event bus.
        NeoForge.EVENT_BUS.register(VisualClientEvents.class);
    }
}
