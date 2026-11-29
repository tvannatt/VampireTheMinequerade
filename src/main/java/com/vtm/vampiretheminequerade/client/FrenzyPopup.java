package com.vtm.vampiretheminequerade.client;


import com.mojang.blaze3d.systems.RenderSystem;
import com.vtm.vampiretheminequerade.VampireTheMinequerade;
import com.vtm.vampiretheminequerade.data.VampireData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Optional;

import static com.vtm.vampiretheminequerade.registry.ModAttachments.VAMPIRE_DATA;


@EventBusSubscriber(
        modid = "vampiretheminequerade",
        value = Dist.CLIENT
)
public class FrenzyPopup {
    /* Properties */
    private static final ResourceLocation FRENZY_POP = ResourceLocation.fromNamespaceAndPath(VampireTheMinequerade.MODID, "frenzy_popup");
    private static final ResourceLocation TOAST = ResourceLocation.withDefaultNamespace("toast/advancement");
    private static final int OFFSET_CXHAIR = 60; // Push the toast under the crosshair.
    private static final Component FRENZY_TEXT = Component.translatable("message.vampiretheminequerade.frenzy")
            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
    private static final float SCALE = 0.75f;
    private static final int BOX_WIDTH = 160;
    private static final long FADE_TICKS = 20;
    private static final int BOX_HEIGHT = 32;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int POPUP_DURATION_TICKS = 60; // 3 seconds at 20 TPS
    private static boolean wasFrenzied;
    private static int popupTicks;

    /* Event Handlers */
    @SubscribeEvent
    public static void onRegisterGUI(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, FRENZY_POP, FrenzyPopup::renderPopup);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            wasFrenzied = false;
            popupTicks = 0;
            return;
        }

        Optional<VampireData> vData = player.getExistingData(VAMPIRE_DATA);
        boolean isFrenzied = vData.isPresent() && vData.get().isFrenzied();

        if (isFrenzied && !wasFrenzied) {
            popupTicks = POPUP_DURATION_TICKS;
        } else if (popupTicks > 0) {
            popupTicks--;
        }
        wasFrenzied = isFrenzied;
    }

    /* Renderer */
    private static void renderPopup(GuiGraphics graphics, DeltaTracker dt) {
        if (popupTicks <= 0) { return; }

        int gWidth = graphics.guiWidth() / 2;
        int gHeight = graphics.guiHeight() / 2 + OFFSET_CXHAIR;

        float partialTick = dt.getGameTimeDeltaPartialTick(false);
        float elapsed = POPUP_DURATION_TICKS - popupTicks + partialTick;
        float remaining = popupTicks - partialTick;
        float alpha = Math.min(1.0F, Math.min(elapsed, remaining) / FADE_TICKS);

        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        graphics.pose().pushPose();
        graphics.pose().translate(gWidth, gHeight, 0);
        graphics.pose().scale(SCALE, SCALE, 1);
        graphics.blitSprite(TOAST, -BOX_WIDTH / 2, -BOX_HEIGHT / 2, BOX_WIDTH, BOX_HEIGHT);
        Font font = Minecraft.getInstance().font;
        graphics.drawCenteredString(font, FRENZY_TEXT, 0, -font.lineHeight / 2, TEXT_COLOR);
        graphics.pose().popPose();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }


}
