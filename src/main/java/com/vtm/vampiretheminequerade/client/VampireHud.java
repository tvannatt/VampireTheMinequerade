package com.vtm.vampiretheminequerade.client;

import com.vtm.vampiretheminequerade.VampireTheMinequerade;
import com.vtm.vampiretheminequerade.data.VampireData;
import com.vtm.vampiretheminequerade.event.FrenzyEvents;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Optional;

import static com.vtm.vampiretheminequerade.registry.ModAttachments.VAMPIRE_DATA;

@EventBusSubscriber (
        modid = "vampiretheminequerade",
        value = Dist.CLIENT
)
public final class VampireHud {

    // ---------- GUI Textures ---------
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "hud/blood_bar/background");
    private static final ResourceLocation BLOOD_DROP = ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "hud/blood_bar/drop");
    private static final ResourceLocation BLOOD_BAR = ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "hud/blood_bar/fill");
    private static final ResourceLocation BLOOD_BAR_FRENZY = ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "hud/blood_bar/fill_frenzy");
    private static final ResourceLocation NOTCH = ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "hud/blood_bar/notch");
    private static final ResourceLocation OUTLINE_FRENZY = ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "hud/blood_bar/frenzy_outline");
    private static final int INNER_WIDTH = 70;

    // ---------- Handlers ----------
    @SubscribeEvent
    public static void bloodBarHandler(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL,
                            ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "blood_bar"),
                            VampireHud::renderBloodBar);
    }

    @SubscribeEvent
    public static void rightBarHandler(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.FOOD_LEVEL) && !event.getName().equals(VanillaGuiLayers.AIR_LEVEL)) { return; }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.getExistingData(VAMPIRE_DATA).isEmpty()) { return;}

        event.setCanceled(true);
    }

    // ---------- Renderers ----------

    private static void renderBloodBar(GuiGraphics graphics, DeltaTracker dt) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) { return; }

        Optional<VampireData> vData = player.getExistingData(VAMPIRE_DATA);
        if (vData.isEmpty()) { return; }

        if (player.isCreative() || player.isSpectator()) { return; }

        VampireData data = vData.get();
        boolean frenzied = data.isFrenzied();
        boolean low = data.blood() < FrenzyEvents.BLOOD_THRESHOLD;

        // Blood bar position.
        int rWidth = graphics.guiWidth() / 2 + 91;
        int lWidth = rWidth - 72;
        int hTop = graphics.guiHeight() - 38;
        int filled = INNER_WIDTH * data.blood() / VampireData.BLOOD_MAX;
        float pulse = pulse(low, frenzied);

        graphics.blitSprite(BACKGROUND, lWidth, hTop, 72, 5);

        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, pulse);
        graphics.blitSprite(frenzied ? BLOOD_BAR_FRENZY : BLOOD_BAR,
                INNER_WIDTH, 3, 0, 0, lWidth + 1, hTop + 1, filled, 3);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        // Notch at the frenzy threshold.
        int notchX = lWidth + 1 + Math.round(INNER_WIDTH * FrenzyEvents.BLOOD_THRESHOLD / (float) VampireData.BLOOD_MAX);
        graphics.blitSprite(NOTCH, notchX, hTop, 1, 5);

        if (frenzied) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 0.5F * pulse);
            graphics.blitSprite(OUTLINE_FRENZY, lWidth - 1, hTop - 1, 74, 7);
        }

        // Blood drop
        graphics.setColor(1.0F, 1.0F, 1.0F, pulse);
        graphics.blitSprite(BLOOD_DROP, lWidth - 9, hTop - 2, 5, 8);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    // ---------- Helpers ----------

    /* Pulse - faster while frenzied, slower while low on blood, steady otherwise. */
    private static float pulse(boolean low, boolean frenzied) {
        long t = Util.getMillis();
        if (frenzied) { return (float) (0.75 + 0.25 * Math.sin(t / 110.0)); }
        if (low) { return (float) (0.65 + 0.35 * Math.sin(t / 260.0)); }
        return 1.0F;
    }
}


