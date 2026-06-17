package com.cobblemoninspector.client;

import com.cobblemoninspector.client.hud.InspectorHud;
import com.cobblemoninspector.client.listener.BattleEventListener;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class CobblemonInspectorClient implements ClientModInitializer {
    public static final String MOD_ID = "cobblemoninspector";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final InspectorHud HUD = new InspectorHud();

    @Override
    public void onInitializeClient() {
        LOGGER.info("[CobblemonInspector] Init");
        HudRenderCallback.EVENT.register((ctx, delta) -> HUD.render(ctx, delta));
        BattleEventListener.register();
        LOGGER.info("[CobblemonInspector] Ready");
    }
}
