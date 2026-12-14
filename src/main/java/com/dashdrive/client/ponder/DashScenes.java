package com.dashdrive.client.ponder;

import com.dashdrive.DashDrive;
import com.dashdrive.DashboardBlock;
import com.dashdrive.DashboardBlockEntity;
import com.dashdrive.Gear;
import com.dashdrive.GearboxBlockEntity;
import com.dashdrive.TopPart;
import com.dashdrive.TransmissionBlock;
import com.dashdrive.TransmissionBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

/**
 * The guide scenes. The structures they play in are written by the asset script; the positions here have to
 * match it. Text is looked up from the language file in the order it appears in each scene.
 */
public final class DashScenes {
    // "controls": one dashboard, with a Redstone Link on a lamp behind it on each side
    private static final BlockPos BOARD = new BlockPos(2, 1, 1);
    private static final BlockPos LAMP_LEFT = new BlockPos(3, 1, 3);
    private static final BlockPos LAMP_RIGHT = new BlockPos(1, 1, 3);

    public static void dashboard(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("dashboard", "Building a Dashboard");
        start(scene);
        BlockPos middle = new BlockPos(2, 1, 2);
        set(scene, middle, DashboardBlock.LEFT, false);
        set(scene, middle, DashboardBlock.RIGHT, false);
        show(scene, util, middle);
        scene.idle(10);
        say(scene, "The Dashboard is where all your car's controls are mounted",
                util.vector().topOf(middle), 70);

        show(scene, util, middle.east());
        scene.idle(5);
        show(scene, util, middle.west());
        set(scene, middle, DashboardBlock.LEFT, true);
        set(scene, middle, DashboardBlock.RIGHT, true);
        scene.idle(10);
        say(scene, "Dashboards placed side by side join into one long board",
                util.vector().topOf(middle.east()), 70);

        click(scene, util, middle, DashDrive.STEERING_WHEEL.get().getDefaultInstance(), 30);
        scene.idle(7);
        set(scene, middle, DashboardBlock.TOP, TopPart.WHEEL);
        say(scene, "Right-click a part onto a board to mount it. A blue box shows where it will go",
                util.vector().topOf(middle), 80);

        click(scene, util, middle, DashDrive.PEDALS.get().getDefaultInstance(), 30);
        scene.idle(7);
        set(scene, middle, DashboardBlock.PEDALS, true);
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(middle), Pointing.DOWN, 40).rightClick();
        say(scene, "Right-click a board with an empty hand to drive. Press Shift to stop",
                util.vector().topOf(middle), 80);
        scene.overlay().showControls(util.vector().topOf(middle), Pointing.DOWN, 40).rightClick().whileSneaking();
        say(scene, "Shift + right-click opens the link menu, to set Redstone Link frequencies",
                util.vector().topOf(middle), 80);
    }

    public static void wheel(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("steering_wheel", "Steering with the Wheel");
        controlsStage(scene, util);

        click(scene, util, BOARD, DashDrive.STEERING_WHEEL.get().getDefaultInstance(), 30);
        scene.idle(7);
        set(scene, BOARD, DashboardBlock.TOP, TopPart.WHEEL);
        say(scene, "Right-click a Dashboard with the Steering Wheel to mount it", util.vector().topOf(BOARD), 70);
        links(scene, util);
        say(scene, "Its signals travel by Redstone Link to the rest of your vehicle",
                util.vector().topOf(LAMP_LEFT.above()), 70);

        scene.addKeyframe();
        steer(scene, util, -15);
        power(scene, util, LAMP_LEFT, true);
        say(scene, "While driving, A turns left and sends the Left signal", util.vector().topOf(LAMP_LEFT), 70);
        power(scene, util, LAMP_LEFT, false);
        steer(scene, util, 15);
        power(scene, util, LAMP_RIGHT, true);
        say(scene, "D turns right. The further you turn, the stronger the signal",
                util.vector().topOf(LAMP_RIGHT), 70);
        power(scene, util, LAMP_RIGHT, false);
        steer(scene, util, 0);
        scene.idle(20);
    }

    public static void pedals(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("pedals", "Driving with the Pedals");
        controlsStage(scene, util);

        click(scene, util, BOARD, DashDrive.PEDALS.get().getDefaultInstance(), 30);
        scene.idle(7);
        set(scene, BOARD, DashboardBlock.PEDALS, true);
        say(scene, "Pedals fit under any Dashboard", util.vector().centerOf(BOARD), 60);
        links(scene, util);
        scene.addKeyframe();
        power(scene, util, LAMP_LEFT, true);
        say(scene, "W presses the gas and sends the Forward signal", util.vector().topOf(LAMP_LEFT), 70);
        power(scene, util, LAMP_LEFT, false);
        power(scene, util, LAMP_RIGHT, true);
        say(scene, "S drives backward. With neither held, the Brake signal is on",
                util.vector().topOf(LAMP_RIGHT), 70);
        power(scene, util, LAMP_RIGHT, false);
        scene.idle(10);
    }

    public static void throttle(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("throttle", "The Throttle Lever");
        start(scene);
        BlockPos board = new BlockPos(2, 1, 2);
        show(scene, util, board);
        scene.idle(10);
        click(scene, util, board, DashDrive.THROTTLE.get().getDefaultInstance(), 30);
        scene.idle(7);
        set(scene, board, DashboardBlock.TOP, TopPart.THROTTLE);
        say(scene, "An airplane-style lever with 15 steps of power", util.vector().topOf(board), 60);

        scene.addKeyframe();
        for (int step = 3; step <= 15; step += 3) {
            lever(scene, util, board, step);
            scene.idle(8);
        }
        say(scene, "While driving, Space pushes the lever up and Ctrl pulls it back",
                util.vector().topOf(board), 80);
        say(scene, "It stays where you leave it, even after you stop driving", util.vector().topOf(board), 70);
        for (int step = 12; step >= 0; step -= 3) {
            lever(scene, util, board, step);
            scene.idle(8);
        }
        scene.idle(20);
    }

    public static void buttons(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("buttons", "Buttons and Switches");
        start(scene);
        BlockPos board = new BlockPos(2, 1, 2);
        Selection selection = util.select().position(board);
        show(scene, util, board);
        scene.idle(10);
        // square, push, toggle, stop: two bits each
        scene.world().modifyBlockEntityNBT(selection, DashboardBlockEntity.class,
                nbt -> nbt.putInt("ButtonStyles", 1 << 2 | 2 << 4 | 3 << 6));
        ItemStack[] items = {DashDrive.BUTTON.get().getDefaultInstance(),
                DashDrive.PUSH_BUTTON.get().getDefaultInstance(),
                DashDrive.TOGGLE_SWITCH.get().getDefaultInstance(),
                DashDrive.STOP_BUTTON.get().getDefaultInstance()};
        for (int i = 0; i < items.length; i++) {
            click(scene, util, board, items[i], 12);
            scene.idle(5);
            set(scene, board, DashboardBlock.BUTTONS, i + 1);
            scene.idle(12);
        }
        say(scene, "Up to four buttons or switches fit on one Dashboard", util.vector().topOf(board), 70);

        scene.addKeyframe();
        press(scene, util, board, 0b0001);
        say(scene, "Right-click one to switch it on. Its lamp lights up and it sends a signal",
                util.vector().topOf(board), 80);
        press(scene, util, board, 0b0011);
        scene.idle(10);
        press(scene, util, board, 0b0001);
        say(scene, "The Push Button springs back. The others stay on until clicked again",
                util.vector().topOf(board), 80);
        press(scene, util, board, 0b0101);
        scene.idle(15);
        press(scene, util, board, 0b1101);
        scene.idle(30);
        press(scene, util, board, 0);
        scene.idle(20);
    }

    public static void shifter(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("throttle_box", "The Gear Shifter");
        start(scene);
        BlockPos box = new BlockPos(2, 1, 2);
        show(scene, util, box);
        scene.idle(10);
        say(scene, "The Throttle Box is a gear shifter. It can be placed on floors, walls and ceilings",
                util.vector().topOf(box), 80);
        scene.overlay().showControls(util.vector().topOf(box), Pointing.DOWN, 40).rightClick();
        say(scene, "Right-click it, then hold the knob and slide it into a gear", util.vector().topOf(box), 70);

        scene.addKeyframe();
        for (Gear gear : new Gear[]{Gear.FIRST, Gear.SECOND, Gear.THIRD}) {
            gear(scene, util, box, gear);
            scene.idle(25);
        }
        say(scene, "Higher gears give a stronger redstone signal", util.vector().topOf(box), 70);
        gear(scene, util, box, Gear.NEUTRAL);
        scene.idle(20);
        gear(scene, util, box, Gear.REVERSE);
        say(scene, "R is for reverse, N is neutral", util.vector().topOf(box), 70);
        gear(scene, util, box, Gear.NEUTRAL);
        scene.idle(20);
    }

    public static void breaking(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gear_damage", "Shift one gear at a time");
        start(scene);
        BlockPos box = new BlockPos(2, 1, 2);
        show(scene, util, box);
        scene.idle(10);
        gear(scene, util, box, Gear.FIRST);
        say(scene, "Take the gears in order: 1, 2, 3 and so on, both up and down", util.vector().topOf(box), 70);

        scene.addKeyframe();
        gear(scene, util, box, Gear.SIXTH);
        scene.idle(10);
        scene.world().modifyBlockEntityNBT(util.select().position(box), GearboxBlockEntity.class, nbt -> {
            nbt.putBoolean("Broken", true);
            nbt.putInt("Gear", Gear.NEUTRAL.ordinal());
        });
        scene.effects().emitParticles(util.vector().topOf(box),
                scene.effects().simpleParticleEmitter(ParticleTypes.LARGE_SMOKE, Vec3.ZERO), 2, 40);
        scene.overlay().showText(80).text("Skipping from 1 to 6 strips the gears. No power comes out")
                .colored(PonderPalette.RED).pointAt(util.vector().topOf(box)).placeNearTarget();
        scene.idle(90);

        scene.addKeyframe();
        click(scene, util, box, item("create", "andesite_alloy"), 40);
        scene.idle(20);
        scene.world().modifyBlockEntityNBT(util.select().position(box), GearboxBlockEntity.class,
                nbt -> nbt.putBoolean("Broken", false));
        scene.effects().indicateSuccess(box);
        scene.overlay().showText(70).text("Right-click with Andesite Alloy to repair it")
                .colored(PonderPalette.GREEN).pointAt(util.vector().topOf(box)).placeNearTarget();
        scene.idle(80);
    }

    public static void gearBox(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gear_box", "Changing speed with the Gear Box");
        start(scene);

        BlockPos box = new BlockPos(2, 1, 2);
        BlockPos shifter = new BlockPos(2, 1, 0);
        Selection boxSelection = util.select().position(box);
        Selection input = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection output = util.select().fromTo(0, 1, 2, 1, 1, 2);

        show(scene, util, shifter);
        scene.idle(10);
        click(scene, util, shifter, DashDrive.TRANSMISSION_ITEM.get().getDefaultInstance(), 40);
        say(scene, "First click a Throttle Box while holding the Gear Box, to link them",
                util.vector().topOf(shifter), 70);

        show(scene, util, box);
        scene.world().modifyBlock(box, s -> s.setValue(TransmissionBlock.LINKED, true), false);
        scene.world().modifyBlockEntityNBT(boxSelection, TransmissionBlockEntity.class, nbt -> {
            nbt.putIntArray("Shifter", new int[]{0, 0, -2});
            nbt.put("Source", NbtUtils.writeBlockPos(box.east()));
        });
        scene.idle(10);
        scene.world().showSection(input, Direction.WEST);
        scene.world().showSection(output, Direction.EAST);
        scene.world().setKineticSpeed(input, 32);
        scene.world().setKineticSpeed(boxSelection, 32);
        scene.world().setKineticSpeed(output, 0);
        scene.idle(10);
        say(scene, "Rotational power goes in one side and comes out of the other", util.vector().topOf(box), 70);

        scene.addKeyframe();
        shift(scene, util, shifter, box, output, Gear.FIRST, 16);
        say(scene, "In 1st gear the output turns at half speed", util.vector().topOf(box.west()), 60);
        shift(scene, util, shifter, box, output, Gear.SECOND, 24);
        scene.idle(30);
        shift(scene, util, shifter, box, output, Gear.THIRD, 32);
        say(scene, "In 3rd gear it turns as fast as the input", util.vector().topOf(box.west()), 60);
        shift(scene, util, shifter, box, output, Gear.FOURTH, 40);
        scene.idle(30);
        shift(scene, util, shifter, box, output, Gear.FIFTH, 48);
        scene.idle(30);
        shift(scene, util, shifter, box, output, Gear.SIXTH, 64);
        say(scene, "6th gear doubles the speed", util.vector().topOf(box.west()), 60);

        scene.addKeyframe();
        shift(scene, util, shifter, box, output, Gear.NEUTRAL, 0);
        say(scene, "Neutral cuts the power", util.vector().topOf(box.west()), 60);
        shift(scene, util, shifter, box, output, Gear.REVERSE, -16);
        say(scene, "Reverse turns the output the other way", util.vector().topOf(box.west()), 60);
    }

    public static void remote(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("link_remote", "Linking with the Link Remote");
        controlsStage(scene, util);
        set(scene, BOARD, DashboardBlock.TOP, TopPart.WHEEL);
        links(scene, util);
        ItemStack remote = DashDrive.LINK_REMOTE.get().getDefaultInstance();

        click(scene, util, BOARD, remote, 40);
        say(scene, "Right-click a Dashboard or Throttle Box to read its controls", util.vector().topOf(BOARD), 70);
        scene.overlay().showControls(util.vector().topOf(BOARD), Pointing.DOWN, 50)
                .scroll().whileSneaking().withItem(remote);
        say(scene, "Shift + Scroll picks which control to send", util.vector().topOf(BOARD), 70);

        scene.addKeyframe();
        click(scene, util, LAMP_LEFT.above(), remote, 40);
        scene.overlay().showLine(PonderPalette.GREEN, util.vector().topOf(BOARD),
                util.vector().centerOf(LAMP_LEFT.above()), 80);
        say(scene, "Then right-click a Redstone Link. It is connected, with no frequency items needed",
                util.vector().topOf(LAMP_LEFT), 80);
        steer(scene, util, -15);
        power(scene, util, LAMP_LEFT, true);
        scene.effects().indicateRedstone(LAMP_LEFT.above());
        scene.idle(40);
        power(scene, util, LAMP_LEFT, false);
        steer(scene, util, 0);
        scene.idle(20);
    }

    public static void cutter(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("link_cutter", "Cutting links");
        controlsStage(scene, util);
        set(scene, BOARD, DashboardBlock.TOP, TopPart.WHEEL);
        links(scene, util);
        ItemStack cutter = DashDrive.LINK_CUTTER.get().getDefaultInstance();
        Vec3 board = util.vector().topOf(BOARD);
        scene.overlay().showLine(PonderPalette.GREEN, board, util.vector().centerOf(LAMP_LEFT.above()), 60);
        scene.overlay().showLine(PonderPalette.GREEN, board, util.vector().centerOf(LAMP_RIGHT.above()), 180);
        scene.idle(20);

        click(scene, util, LAMP_LEFT.above(), cutter, 40);
        say(scene, "Right-click a Redstone Link to cut just that link", util.vector().topOf(LAMP_LEFT.above()), 70);
        scene.idle(20);
        scene.addKeyframe();
        click(scene, util, BOARD, cutter, 40);
        say(scene, "Right-click a Dashboard or Throttle Box to cut all of its links", board, 70);
    }

    // ---------------------------------------------------------------- small helpers

    private static void start(SceneBuilder scene) {
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
    }

    private static void controlsStage(SceneBuilder scene, SceneBuildingUtil util) {
        start(scene);
        show(scene, util, BOARD);
        scene.idle(10);
    }

    private static void links(SceneBuilder scene, SceneBuildingUtil util) {
        for (BlockPos lamp : new BlockPos[]{LAMP_LEFT, LAMP_RIGHT})
            scene.world().showSection(util.select().fromTo(lamp, lamp.above()), Direction.DOWN);
        scene.idle(10);
    }

    private static void show(SceneBuilder scene, SceneBuildingUtil util, BlockPos pos) {
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
    }

    private static void say(SceneBuilder scene, String text, Vec3 at, int ticks) {
        scene.overlay().showText(ticks).text(text).pointAt(at).placeNearTarget().attachKeyFrame();
        scene.idle(ticks + 10);
    }

    private static void click(SceneBuilder scene, SceneBuildingUtil util, BlockPos pos, ItemStack stack, int ticks) {
        scene.overlay().showControls(util.vector().topOf(pos), Pointing.DOWN, ticks).rightClick().withItem(stack);
    }

    private static <T extends Comparable<T>> void set(SceneBuilder scene, BlockPos pos, Property<T> property,
                                                      T value) {
        scene.world().modifyBlock(pos, s -> s.setValue(property, value), false);
    }

    private static void power(SceneBuilder scene, SceneBuildingUtil util, BlockPos lamp, boolean on) {
        scene.world().modifyBlock(lamp, s -> on(s.getBlock().getStateDefinition().getProperty("lit"), s, on), false);
        scene.world().modifyBlock(lamp.above(),
                s -> on(s.getBlock().getStateDefinition().getProperty("powered"), s, on), false);
    }

    private static net.minecraft.world.level.block.state.BlockState on(
            Property<?> property, net.minecraft.world.level.block.state.BlockState state, boolean value) {
        return property instanceof BooleanProperty flag ? state.setValue(flag, value) : state;
    }

    private static void steer(SceneBuilder scene, SceneBuildingUtil util, int amount) {
        scene.world().modifyBlockEntityNBT(util.select().position(BOARD), DashboardBlockEntity.class,
                nbt -> nbt.putInt("Steer", amount));
        scene.idle(12);
    }

    private static void lever(SceneBuilder scene, SceneBuildingUtil util, BlockPos board, int step) {
        scene.world().modifyBlockEntityNBT(util.select().position(board), DashboardBlockEntity.class,
                nbt -> nbt.putInt("Throttle", step));
    }

    private static void press(SceneBuilder scene, SceneBuildingUtil util, BlockPos board, int mask) {
        scene.world().modifyBlockEntityNBT(util.select().position(board), DashboardBlockEntity.class,
                nbt -> nbt.putInt("Buttons", mask));
    }

    private static void gear(SceneBuilder scene, SceneBuildingUtil util, BlockPos box, Gear gear) {
        scene.world().modifyBlockEntityNBT(util.select().position(box), GearboxBlockEntity.class,
                nbt -> nbt.putInt("Gear", gear.ordinal()));
    }

    private static void shift(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos shifter, BlockPos box,
                              Selection output, Gear gear, float speed) {
        gear(scene, util, shifter, gear);
        scene.idle(8);
        scene.world().modifyBlockEntityNBT(util.select().position(box), TransmissionBlockEntity.class,
                nbt -> nbt.putInt("Gear", gear.ordinal()));
        scene.world().setKineticSpeed(output, speed);
        scene.idle(12);
    }

    private static ItemStack item(String namespace, String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, path)).getDefaultInstance();
    }
}
