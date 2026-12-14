package com.dashdrive.client;

import com.dashdrive.DashDrive;
import com.dashdrive.GateStick;
import com.dashdrive.Gear;
import com.dashdrive.GearboxBlockEntity;
import com.dashdrive.net.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The H-pattern gate: hold the knob and slide it, type a gear, or use the arrow keys or WASD. */
public class GearScreen extends Screen {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DashDrive.ID, "textures/gui/gears.png");
    private static final int WIDTH = 160, HEIGHT = 150;
    private static final int CENTRE_X = 80, CENTRE_Y = 70, COLUMN = 36, ROW = 36;

    private final BlockPos pos;
    private int left, top;

    /** Not null while the mouse has hold of the knob. */
    private GateStick stick;
    private double grabX, grabY;
    private boolean moved;
    /** The last gear asked for while dragging. */
    private Gear sent;

    private GearScreen(BlockPos pos) {
        super(Component.translatable("screen.dashdrive.gears"));
        this.pos = pos;
    }

    public static void open(BlockPos pos) {
        Minecraft.getInstance().setScreen(new GearScreen(pos));
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
    }

    private GearboxBlockEntity box() {
        return minecraft.level.getBlockEntity(pos) instanceof GearboxBlockEntity box ? box : null;
    }

    private int knobX(Gear gear) {
        return left + CENTRE_X + Math.round(gear.column * COLUMN);
    }

    private int knobY(Gear gear) {
        return top + CENTRE_Y - Math.round(gear.row * ROW);
    }

    private void shift(Gear gear) {
        PacketDistributor.sendToServer(new Network.SetGear(pos, gear.ordinal()));
    }

    @Override
    public void tick() {
        if (box() == null)
            onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        GearboxBlockEntity box = box();
        if (box == null)
            return;
        graphics.drawCenteredString(font, title, left + CENTRE_X, top + 7, 0xFFF2D58A);
        Gear current = stick == null ? box.getGear() : stick.gear();
        int x = stick == null ? knobX(current) : left + CENTRE_X + Math.round(stick.column() * COLUMN);
        int y = stick == null ? knobY(current) : top + CENTRE_Y - Math.round(stick.row() * ROW);
        // The knob sits at (0, 150) in the texture.
        graphics.blit(TEXTURE, x - 12, y - 12, 0, HEIGHT, 24, 24);
        for (Gear gear : Gear.values())
            graphics.drawCenteredString(font, gear.label, knobX(gear), knobY(gear) - 4,
                    gear == current ? 0xFFFFE27A : 0xFFD8D8D8);
        graphics.drawCenteredString(font, Component.translatable("screen.dashdrive.gear_status",
                current.label, current.power), left + CENTRE_X, top + 132, 0xFFFF6A5A);
        graphics.drawCenteredString(font, Component.translatable("screen.dashdrive.gear_hint"),
                left + CENTRE_X, top + HEIGHT + 5, 0xFFD8D8D8);
        graphics.drawCenteredString(font, Component.translatable("screen.dashdrive.watermark"),
                left + CENTRE_X, top + HEIGHT + 17, 0xFFD6AA58);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        graphics.blit(TEXTURE, left, top, 0, 0, WIDTH, HEIGHT);
    }

    private boolean over(Gear gear, double mouseX, double mouseY) {
        return Math.abs(mouseX - knobX(gear)) <= 12 && Math.abs(mouseY - knobY(gear)) <= 12;
    }

    private void drag(double mouseX, double mouseY) {
        if (!moved && Math.abs(mouseX - grabX) < 3 && Math.abs(mouseY - grabY) < 3)
            return;
        moved = true;
        stick.follow((float) ((mouseX - left - CENTRE_X) / COLUMN), (float) ((top + CENTRE_Y - mouseY) / ROW));
        // Shift as the stick travels, so each gate is heard and felt on the way.
        if (stick.gear() != sent) {
            sent = stick.gear();
            shift(sent);
        }
    }

    private void drop() {
        Gear gear = stick.release();
        if (gear != sent)
            shift(gear);
        stick = null;
    }

    /** Gears only change by holding the knob and sliding it; clicking a number does nothing. */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        GearboxBlockEntity box = box();
        if (box == null || button != 0 || !over(box.getGear(), mouseX, mouseY))
            return super.mouseClicked(mouseX, mouseY, button);
        stick = new GateStick(box.getGear());
        sent = box.getGear();
        grabX = mouseX;
        grabY = mouseY;
        moved = false;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (stick == null)
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        drag(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (stick == null || button != 0)
            return super.mouseReleased(mouseX, mouseY, button);
        drop();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        GearboxBlockEntity box = box();
        if (box != null && stick == null) {
            if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_6) {
                shift(Gear.byId(Gear.FIRST.ordinal() + key - GLFW.GLFW_KEY_1));
                return true;
            }
            if (key == GLFW.GLFW_KEY_R) {
                shift(Gear.REVERSE);
                return true;
            }
            if (key == GLFW.GLFW_KEY_N || key == GLFW.GLFW_KEY_0) {
                shift(Gear.NEUTRAL);
                return true;
            }
            int dx = key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_A ? -1
                    : key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_D ? 1 : 0;
            int dy = key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W ? 1
                    : key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S ? -1 : 0;
            if (dx != 0 || dy != 0) {
                Gear next = move(box.getGear(), dx, dy);
                if (next != null)
                    shift(next);
                return true;
            }
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    /** The neighbouring gate position in that direction, or null if there is none. */
    private static Gear move(Gear from, int dx, int dy) {
        float column = from.column + dx, row = dy != 0 ? dy : from.row;
        for (Gear gear : Gear.values())
            if (gear != from && gear.column == column && gear.row == row)
                return gear;
        return null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
