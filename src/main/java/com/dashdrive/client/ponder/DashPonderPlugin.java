package com.dashdrive.client.ponder;

import com.dashdrive.DashDrive;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** The "Hold [W] to Ponder" guides for everything in the mod. */
public class DashPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return DashDrive.ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(DashDrive.DASHBOARD_ITEM.getId())
                .addStoryBoard("dashboard", DashScenes::dashboard)
                .addStoryBoard("controls", DashScenes::wheel)
                .addStoryBoard("controls", DashScenes::pedals);
        helper.forComponents(DashDrive.STEERING_WHEEL.getId())
                .addStoryBoard("controls", DashScenes::wheel);
        helper.forComponents(DashDrive.PEDALS.getId())
                .addStoryBoard("controls", DashScenes::pedals);
        helper.forComponents(DashDrive.THROTTLE.getId())
                .addStoryBoard("throttle", DashScenes::throttle);
        helper.forComponents(DashDrive.BUTTON.getId(), DashDrive.PUSH_BUTTON.getId(),
                        DashDrive.TOGGLE_SWITCH.getId(), DashDrive.STOP_BUTTON.getId())
                .addStoryBoard("buttons", DashScenes::buttons);
        helper.forComponents(DashDrive.GEARBOX_ITEM.getId())
                .addStoryBoard("shifter", DashScenes::shifter)
                .addStoryBoard("shifter", DashScenes::breaking);
        helper.forComponents(DashDrive.TRANSMISSION_ITEM.getId())
                .addStoryBoard("gear_box", DashScenes::gearBox);
        helper.forComponents(DashDrive.LINK_REMOTE.getId())
                .addStoryBoard("controls", DashScenes::remote);
        helper.forComponents(DashDrive.LINK_CUTTER.getId())
                .addStoryBoard("controls", DashScenes::cutter);
    }
}
