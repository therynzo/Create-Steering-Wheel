package com.dashdrive.client;

import com.dashdrive.DashDrive;
import com.dashdrive.client.ponder.DashPonderPlugin;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createmod.catnip.lang.FontHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** Create-style item help: "Hold [Shift] for Summary" and "Hold [W] to Ponder". */
@EventBusSubscriber(modid = DashDrive.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class Guides {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new DashPonderPlugin());
        event.enqueueWork(() -> {
            for (DeferredItem<?> entry : List.of(DashDrive.DASHBOARD_ITEM, DashDrive.GEARBOX_ITEM,
                    DashDrive.TRANSMISSION_ITEM, DashDrive.STEERING_WHEEL, DashDrive.PEDALS, DashDrive.THROTTLE,
                    DashDrive.BUTTON, DashDrive.PUSH_BUTTON, DashDrive.TOGGLE_SWITCH, DashDrive.STOP_BUTTON,
                    DashDrive.LINK_REMOTE, DashDrive.LINK_CUTTER)) {
                Item item = entry.get();
                TooltipModifier.REGISTRY.register(item,
                        new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE));
            }
        });
    }
}
