package com.dashdrive.client;

import com.dashdrive.DashDrive;
import com.dashdrive.net.Network;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Shift + scroll picks the control on the Link Remote; plain scroll still changes hotbar slot. */
@EventBusSubscriber(modid = DashDrive.ID, value = Dist.CLIENT)
public final class RemoteScroll {
    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || !mc.player.isShiftKeyDown()
                || !mc.player.getMainHandItem().is(DashDrive.LINK_REMOTE.get()) || event.getScrollDeltaY() == 0)
            return;
        event.setCanceled(true);
        PacketDistributor.sendToServer(new Network.CycleChannel(event.getScrollDeltaY() > 0 ? -1 : 1));
    }
}
