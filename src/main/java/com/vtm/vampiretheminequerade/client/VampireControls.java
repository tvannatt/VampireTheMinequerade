package com.vtm.vampiretheminequerade.client;

import com.vtm.vampiretheminequerade.VampireTheMinequerade;
import com.vtm.vampiretheminequerade.data.FeedingState;
import com.vtm.vampiretheminequerade.data.VampireData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.Optional;

import static com.vtm.vampiretheminequerade.registry.ModAttachments.FEEDING;
import static com.vtm.vampiretheminequerade.registry.ModAttachments.VAMPIRE_DATA;

@EventBusSubscriber(modid = VampireTheMinequerade.MODID, value = Dist.CLIENT)
public final class VampireControls {

    private static boolean locked;
    private static float lockYaw;
    private static float lockPitch;

    /* Handlers */

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        LocalPlayer player = Minecraft.getInstance().player;

        // Client state outlives connection until game restart.
        if (player == null) {
            locked = false;
            return;
        }

        if (!shouldLock(player)) {
            locked = false;
            return;
        }
        if (!locked) {
               lockYaw = player.getYRot();
               lockPitch = player.getXRot();
               locked = true;
        }
        lock(player);
    }

    @SubscribeEvent
    public static void onMovementTick(MovementInputUpdateEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player) || !shouldLock(player)) { return; }

        Input input = event.getInput();
        input.jumping = false;
        input.forwardImpulse = 0.0F;
        input.leftImpulse = 0.0F;
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            locked = false;
            return;
        }
        if (!locked) { return; }
        lock(player);
    }

    /* Helpers */

    private static boolean shouldLock(LocalPlayer player) {
        Optional<VampireData> vData = player.getExistingData(VAMPIRE_DATA);
        Optional<FeedingState> fData = player.getExistingData(FEEDING);
        if (vData.isEmpty() || fData.isEmpty()) { return false; }

        VampireData vState = vData.get();
        FeedingState fState = fData.get();
        return vState.isFrenzied() && fState.isFeeding();
    }


    private static void lock(LocalPlayer player) {
        player.setYRot(lockYaw); player.yRotO = lockYaw;
        player.setXRot(lockPitch); player.xRotO = lockPitch;
        player.setYHeadRot(lockYaw);
    }
}
