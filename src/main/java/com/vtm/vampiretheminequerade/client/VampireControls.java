package com.vtm.vampiretheminequerade.client;

import com.vtm.vampiretheminequerade.VampireTheMinequerade;
import com.vtm.vampiretheminequerade.data.FeedingState;
import com.vtm.vampiretheminequerade.data.VampireData;
import com.vtm.vampiretheminequerade.event.FrenzyEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

import static com.vtm.vampiretheminequerade.registry.ModAttachments.FEEDING;
import static com.vtm.vampiretheminequerade.registry.ModAttachments.VAMPIRE_DATA;

@EventBusSubscriber(modid = VampireTheMinequerade.MODID, value = Dist.CLIENT)
public final class VampireControls {

    private static boolean locked;
    private static float lockYaw;
    private static float lockPitch;
    private static float ZOOM = 0.80F;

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
        if (!(event.getEntity() instanceof LocalPlayer player)) { return; }
        if (!shouldLock(player) && !isFed(player)) { return; }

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

    @SubscribeEvent
    public static void onFovModifier(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (player == null) {return;}
        VampireData vState = player.getExistingDataOrNull(VAMPIRE_DATA);

        if (vState == null) { return; }
        FeedingState fState = player.getExistingDataOrNull(FEEDING);

        if (fState == null) { return; }
        if (!fState.isFeeding()) { return; }

        event.setNewFovModifier(event.getNewFovModifier() * ZOOM);
    }

    /* Helpers */

    static boolean isFrenzied(Player player) {
        return player.getExistingData(VAMPIRE_DATA).map(VampireData::isFrenzied).orElse(false);
    }

    static boolean isHungry(Player player) {
       return player.getExistingData(VAMPIRE_DATA).map(data -> data.blood() < FrenzyEvents.BLOOD_THRESHOLD).orElse(false);
    }

    static boolean isFeeding(Player player) {
        return player.getExistingData(FEEDING).map(FeedingState::isFeeding).orElse(false);
    }

    private static boolean isFed(LocalPlayer player) {
        for (Player other : player.level().players()) {
            FeedingState fState = other.getExistingDataOrNull(FEEDING);
            if (fState != null && player.getUUID().equals(fState.victim())) { return true; }
        }
        return false;
    }

    private static boolean shouldLock(LocalPlayer player) {
        return isFrenzied(player) && isFeeding(player);
    }

    private static void lock(LocalPlayer player) {
        player.setYRot(lockYaw); player.yRotO = lockYaw;
        player.setXRot(lockPitch); player.xRotO = lockPitch;
        player.setYHeadRot(lockYaw);
    }
}
