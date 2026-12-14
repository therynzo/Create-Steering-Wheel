# Create: Steering Wheel 1.0

![logo](src/main/resources/logo.png)

**Official Made By CocoStudio.** An add-on for Create; not affiliated with the Create team.

Upgrading from the old `dashdrive` test jar: delete the old jar first.

Minecraft 1.21.1, NeoForge 21.1.x, Create 6.0.10+. Made to work with Create Aeronautics / Sable vehicles.

## Build the jar
This source has not been compiled or tested in game yet. Pick one way:

**On your PC:** install Java 21 (JDK), unzip, open a terminal in this folder, run
`gradlew.bat build` (Windows) or `sh gradlew build` (Linux/Mac). The first run downloads a lot and takes a while.

**On GitHub:** upload the whole folder, including the hidden `.github` folder, to a new repository.
Open the Actions tab, wait for "Build mod", download `create-steering-wheel-jar`.

The jar is in `build/libs/`. Put it in `mods/` on both client and server.
If the build fails, send the error text back and it can be fixed.

## Parts
| Item | Goes | Notes |
|---|---|---|
| Dashboard | placed | side-by-side boards facing the same way join, up to 16 either side |
| Steering Wheel | on top of a board | A / D |
| Pedals | under a board | W / S, can share a board with any top part |
| Throttle Lever | on top of a board | holds its position, 0 to 15 |
| Square Button | on top, up to 4 per board | on/off |
| Push Button | on top | on for half a second, then springs back |
| Toggle Switch | on top | on/off lever |
| Stop Button | on top | big on/off mushroom button |

One board holds a wheel, OR a throttle, OR buttons on top.

## Placing
Hold a part and look at a dashboard: a blue box shows where it will go (red = that spot is taken).
Holding a Dashboard, Throttle Box or Gear Box shows a blue box where the block will be placed.

## In-game guides
Every item works like a Create item: hover over it and **hold W to Ponder** for an animated 3D guide,
or **hold Shift** for a short summary.

## Controls
| Action | How |
|---|---|
| Mount a part | right-click the board holding it |
| Set links | Shift + right-click a board with an empty main hand (shows that board's parts) |
| Drive | right-click any board in the row, not on a button or lever |
| Steer / pedals | A D / W S |
| Throttle while driving | Space up, Ctrl down |
| Throttle by hand | right-click its far half to raise, near half to lower |
| Toggle a button | right-click it |
| Unlink (stop driving) | Shift |
| Speed hologram | look at a board, or drive |
| Remove parts | right-click with a wrench, one part at a time |

## Throttle Box (gear shifter)
A slab-like block that mounts on floors, walls and ceilings.
All items are in the "Create Steering Wheel" creative tab. It works on its own, without a dashboard.

| Action | How |
|---|---|
| Change gear with the mouse | right-click the box, then hold the knob and slide it along the gate (N is above R) |
| Change gear with keys | W / Up = one gear up, S / Down = one gear down, or press 1-6 / R / N |
| Repair broken gears | right-click the Throttle Box or Gear Box with Andesite Alloy (uses 1) |
| Set links | Shift + right-click with an empty main hand |

| Gear | N | 1 | 2 | 3 | 4 | 5 | 6 | R |
|---|---|---|---|---|---|---|---|---|
| Speed signal | 0 | 3 | 5 | 7 | 10 | 12 | 15 | 3 |

Link rows: **Speed** (the signal in the table above) and **Reverse** (15 while in R; put it on a Gearshift).
Gear changes play their own sounds.

**Shift one gear at a time.** Skipping a gear (for example 1 to 6, 6 to 1, or 3 to R) breaks the gears:
no power until repaired with Andesite Alloy. Start from 1 or R. After 5 seconds in neutral the box counts
as stopped, so you can start from 1 again. Numbers shown in red on the gear screen would break it.
Halfway into a gear is enough; let go anywhere else and it returns to neutral. On a phone, long-press
the knob, then slide.
While the gear screen is open the dashboard reads no keys, so the Brake row turns on for that moment.

## Gear Box (powered, gear shifter controlled)
A full block with a shaft at both ends. Power it from either end (Creative Motor, water wheel, engine...)
and the other end turns at a speed set by your Throttle Box.

1. Hold the Gear Box and right-click a Throttle Box. The item starts to shimmer.
2. Place the Gear Box within 32 blocks. It shows a blue glow and gear lamps.
3. Connect a shaft with power to one end and your machine to the other.
4. Right-click the Throttle Box and change gear.

| Gear | N | 1 | 2 | 3 | 4 | 5 | 6 | R |
|---|---|---|---|---|---|---|---|---|
| Output speed | stop | x0.5 | x0.75 | x1 | x1.25 | x1.5 | x2 | x0.5 backwards |

- With 64 RPM in: 1st gives 32, 3rd gives 64, 6th gives 128.
- The output never goes above Create's maximum speed (256 RPM by default).
- Higher gears use more stress from your power source, as usual in Create.
- A Gear Box with no Throttle Box passes power straight through.
- Wear Engineer's Goggles and look at it to read the gear and output speed.
- Shift + right-click with a Create Wrench picks up a Gear Box, Throttle Box or Dashboard.
- Shift + right-click the air with the item to clear a stored link before placing.
- To link a placed Gear Box to another Throttle Box, break it and repeat the steps.

## Buttons
The colour follows the slot: red, yellow, green, blue from the driver's left. Each has a lamp at its
top right: green when on, red when off. Styles can be mixed on one board.

## Link Remote (wireless setup)
1. Right-click a dashboard or Throttle Box. The remote reads every part, including joined boards.
2. Shift + scroll to pick a control (or right-click the air to step through).
3. Put a Create Redstone Link on the machine and right-click it with the remote. It becomes a receiver
   with the right frequency. If the control had no frequency, an unused pair of dyes is chosen.

While you hold the remote, outlines, wires and name tags show the board and its linked receivers.
Shift + right-click the air clears the remote. Receivers follow if you change the frequency in the menu.

## Link Cutter
Right-click a linked Redstone Link to cut it, or a dashboard / Throttle Box to cut all links made with
the remote. While held, existing links show in red.

Moving a vehicle keeps links. If a remote stops finding its board after assembling, click the board again.

## Links
Each row takes two frequency items, the same as a Create Redstone Link. Click a slot with an item
(nothing is consumed). The red slot is the first frequency, the blue slot the second.
Click with an empty cursor or shift-click to clear a slot. The tick closes the menu, the bin clears all links.
Put receiving Redstone Links with the same two items, in the same order, on your machine.

| Row | Signal | Typical use |
|---|---|---|
| Forward (W) | 15 while held | anything that runs only when driving forward |
| Backward (S) | 15 while held | Gearshift on the drive shaft |
| Brake (idle) | 15 while neither W nor S is held | Clutch and/or Wheel Mount brakes |
| Left (A) / Right (D) | ramps 0 to 15 | the two sides of the front Wheel Mounts |
| Throttle 0-15 | lever position | burners, propellers, anything taking analog redstone |
| Throttle at 0 | 15 when lever is fully down | Clutch |
| Red/Yellow/Green/Blue button | 15 while switched on | lights, doors, engines |

Buttons and the throttle stay as you left them after you stop driving.

A simple car: engine -> Clutch -> Gearshift -> rear wheels. Brake row to the Clutch, S row to the Gearshift,
A and D rows to the front wheels. If it steers the wrong way, swap the A and D items.
Sit on a seat so you stay with the moving car. The driver must stay within 8 blocks of the board being driven.

## Recipes
- Dashboard: `B R B / P A P / P _ P` (B brass ingot, R redstone link, P spruce planks, A andesite casing)
- Steering wheel: `_ I _ / I S I / _ I _` (I andesite alloy, S shaft)
- Pedals: `I _ I / A _ A` (I iron ingot, A andesite alloy)
- Throttle lever: red dye, lever, andesite alloy in a column
- Throttle Box: `_ B _ / _ S _ / A C A` (B brass ingot, S shaft, A andesite alloy, C andesite casing)
- Push Button, Toggle Switch (4): wooden button or lever, redstone, andesite alloy in a column
- Stop Button (4): red dye, stone button, andesite alloy in a column
- Gear Box: `B C B / S G S / B C B` (B brass ingot, C cogwheel, S shaft, G andesite casing)
- Link Remote: `_ L _ / A B A / _ A _` (L redstone link, A andesite alloy, B stone button)
- Link Cutter: `I _ I / _ S _ / A _ A` (I iron ingot, S shears, A andesite alloy)
- Square Button (4): stone button, redstone, andesite alloy in a column
