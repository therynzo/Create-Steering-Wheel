package com.dashdrive.client;

import com.dashdrive.ButtonStyle;
import com.dashdrive.DashDrive;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = DashDrive.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class DashDriveClient {
    public static final ModelResourceLocation WHEEL_MODEL = part("steering_wheel");
    public static final ModelResourceLocation LEVER_MODEL = part("throttle_lever");
    public static final ModelResourceLocation GEAR_STICK_MODEL = part("gear_stick");
    private static final String[] COLORS = {"red", "yellow", "green", "blue"};
    /** [style][colour][off, on] */
    public static final ModelResourceLocation[][][] BUTTON_MODELS = new ModelResourceLocation[4][4][2];
    public static final ModelResourceLocation LED_OFF = part("led_off");
    public static final ModelResourceLocation LED_ON = part("led_on");
    public static final ModelResourceLocation GEAR_LOW = part("gear_box_low");
    public static final ModelResourceLocation GEAR_HIGH = part("gear_box_high");
    public static final ModelResourceLocation SELECTOR = part("gear_box_selector");
    public static final ModelResourceLocation GEAR_LAMP = part("gear_box_lamp");

    static {
        for (ButtonStyle style : ButtonStyle.values())
            for (int i = 0; i < 4; i++) {
                String name = "button_" + style.name().toLowerCase(java.util.Locale.ROOT) + "_" + COLORS[i];
                BUTTON_MODELS[style.ordinal()][i][0] = part(name + "_off");
                BUTTON_MODELS[style.ordinal()][i][1] = part(name + "_on");
            }
    }

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(DashDrive.ID, "block/" + name));
    }

    @SubscribeEvent
    public static void models(ModelEvent.RegisterAdditional event) {
        event.register(WHEEL_MODEL);
        event.register(LEVER_MODEL);
        event.register(GEAR_STICK_MODEL);
        event.register(LED_OFF);
        event.register(LED_ON);
        event.register(GEAR_LOW);
        event.register(GEAR_HIGH);
        event.register(SELECTOR);
        event.register(GEAR_LAMP);
        for (ModelResourceLocation[][] style : BUTTON_MODELS)
            for (ModelResourceLocation[] button : style) {
                event.register(button[0]);
                event.register(button[1]);
            }
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DashDrive.DASHBOARD_BE.get(), DashboardRenderer::new);
        event.registerBlockEntityRenderer(DashDrive.GEARBOX_BE.get(), GearboxRenderer::new);
        event.registerBlockEntityRenderer(DashDrive.TRANSMISSION_BE.get(), TransmissionRenderer::new);
    }

    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent event) {
        event.register(DashDrive.LINK_MENU.get(), LinkScreen::new);
    }
}
