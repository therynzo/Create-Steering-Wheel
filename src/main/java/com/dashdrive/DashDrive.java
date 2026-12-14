package com.dashdrive;

import com.dashdrive.net.Network;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(DashDrive.ID)
public class DashDrive {
    public static final String ID = "dashdrive";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GEAR_SHIFT_SOUND = sound("gear_shift");
    public static final DeferredHolder<SoundEvent, SoundEvent> GEAR_REVERSE_SOUND = sound("gear_reverse");
    public static final DeferredHolder<SoundEvent, SoundEvent> GEAR_NEUTRAL_SOUND = sound("gear_neutral");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ID, name)));
    }

    public static final DeferredBlock<DashboardBlock> DASHBOARD = BLOCKS.register("dashboard",
            () -> new DashboardBlock(BlockBehaviour.Properties.of().strength(2f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> DASHBOARD_ITEM = ITEMS.registerSimpleBlockItem(DASHBOARD);
    public static final DeferredBlock<GearboxBlock> GEARBOX = BLOCKS.register("throttle_box",
            () -> new GearboxBlock(BlockBehaviour.Properties.of().strength(2f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> GEARBOX_ITEM = ITEMS.registerSimpleBlockItem(GEARBOX);
    public static final DeferredBlock<TransmissionBlock> TRANSMISSION = BLOCKS.register("gear_box",
            () -> new TransmissionBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.WOOD).noOcclusion()
                    .lightLevel(state -> state.getValue(TransmissionBlock.LINKED) ? 7 : 0)));
    public static final DeferredItem<TransmissionItem> TRANSMISSION_ITEM = ITEMS.register("gear_box",
            () -> new TransmissionItem(TRANSMISSION.get(), new Item.Properties()));
    public static final DeferredItem<Item> STEERING_WHEEL = ITEMS.registerSimpleItem("steering_wheel");
    public static final DeferredItem<Item> PEDALS = ITEMS.registerSimpleItem("pedals");
    public static final DeferredItem<Item> THROTTLE = ITEMS.registerSimpleItem("throttle");
    public static final DeferredItem<Item> BUTTON = ITEMS.registerSimpleItem("button");
    public static final DeferredItem<Item> PUSH_BUTTON = ITEMS.registerSimpleItem("push_button");
    public static final DeferredItem<Item> TOGGLE_SWITCH = ITEMS.registerSimpleItem("toggle_switch");
    public static final DeferredItem<Item> STOP_BUTTON = ITEMS.registerSimpleItem("stop_button");
    public static final DeferredItem<Item> LINK_REMOTE = ITEMS.register("link_remote",
            () -> new LinkRemoteItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LINK_CUTTER = ITEMS.register("link_cutter",
            () -> new LinkCutterItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DashboardBlockEntity>> DASHBOARD_BE =
            BLOCK_ENTITIES.register("dashboard",
                    () -> BlockEntityType.Builder.of(DashboardBlockEntity::new, DASHBOARD.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GearboxBlockEntity>> GEARBOX_BE =
            BLOCK_ENTITIES.register("throttle_box",
                    () -> BlockEntityType.Builder.of(GearboxBlockEntity::new, GEARBOX.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransmissionBlockEntity>> TRANSMISSION_BE =
            BLOCK_ENTITIES.register("gear_box",
                    () -> BlockEntityType.Builder.of(TransmissionBlockEntity::new, TRANSMISSION.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<LinkMenu>> LINK_MENU =
            MENUS.register("links", () -> IMenuTypeExtension.create(LinkMenu::new));

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.dashdrive"))
                .withTabFactory(BannerTab::new)
                .icon(() -> STEERING_WHEEL.get().getDefaultInstance())
                .displayItems((params, out) -> {
                    out.accept(DASHBOARD_ITEM.get());
                    out.accept(GEARBOX_ITEM.get());
                    out.accept(TRANSMISSION_ITEM.get());
                    out.accept(STEERING_WHEEL.get());
                    out.accept(PEDALS.get());
                    out.accept(THROTTLE.get());
                    out.accept(BUTTON.get());
                    out.accept(PUSH_BUTTON.get());
                    out.accept(TOGGLE_SWITCH.get());
                    out.accept(STOP_BUTTON.get());
                    out.accept(LINK_REMOTE.get());
                    out.accept(LINK_CUTTER.get());
                })
                .build());
    }

    public DashDrive(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
        SOUNDS.register(bus);
        bus.addListener(Network::register);
        NeoForge.EVENT_BUS.addListener(DashDrive::allowSneakUse);
    }

    /** Lets shift + right-click reach the dashboard even with something in the off hand. */
    private static void allowSneakUse(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().isShiftKeyDown() && event.getEntity().getMainHandItem().isEmpty()
                && (event.getLevel().getBlockState(event.getPos()).is(DASHBOARD.get())
                || event.getLevel().getBlockState(event.getPos()).is(GEARBOX.get())))
            event.setUseBlock(TriState.TRUE);
    }
}
