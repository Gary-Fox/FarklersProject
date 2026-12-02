# Farklers Voxel World

A Minecraft-style voxel world built in Java with LWJGL 2 and OpenGL on Apache Netbeans

## Features

- **Procedural terrain.** Each world is generated from a seed using layered
  simplex noise: a low-persistence noise for rolling hills plus a rarer,
  larger noise for mountains. Columns are filled in layers (bedrock, stone,
  dirt, then grass or sand) with water below sea level.
- **Two terrain modes.** A natural, Minecraft-like mode and an "alien" mode
  with flat ground broken up by tall karst-like spikes and alien blocks.
- **Multi-chunk world.** A 5 × 5 grid of 30 × 30 × 30 chunks rendered with
  vertex buffer objects (VBOs).
- **Texture mapping.** All blocks are textured from a single 16 × 16 tile
  atlas (`terrain.png`), with per-face textures (for example, grass has a
  grass top, dirt bottom, and grass-edged sides).
- **First-person camera** with mouse look and WASD movement, plus a light
  that follows the player.
- **Collision detection** (always on). The player is an axis-aligned
  bounding box (AABB) tested against the chunk grid. Movement is resolved
  one axis at a time so the player slides along walls.
- **Toggleable gravity** with jumping, landing, and a respawn if you fall
  off the world.
- **Block breaking and placing with ray casting.** A ray is cast from the
  eye along the view direction and stepped through the block grid (3D DDA)
  to find the first solid block. The targeted block is outlined.
- **Save/load menu.** Save the current world's seed to a slot and load it
  later. Saves are stored in the `Saves/` folder.

## Controls

| Key / Input | Action |
|---|---|
| Mouse | Look around |
| W / A / S / D | Move forward / left / back / right |
| Space | Fly up (gravity off) / Jump (gravity on) |
| Left Shift | Fly down (gravity off) |
| Right Shift or Q (hold) | Move faster |
| G | Toggle gravity |
| Left click | Break the targeted block (bedrock can't be broken) |
| Right click | Place the held block |
| Scroll wheel | Change the held block type |
| 0 | Switch to normal terrain |
| 1 | Switch to alien terrain |
| Left Ctrl + = | Generate a new world with a random seed |
| Tab | Open / close the save and load menu |
| Esc | Quit |

## Requirements

- **JDK 25 or newer** (the code uses flexible constructor bodies)
- **LWJGL 2.9.2**: `lwjgl.jar`, `lwjgl_util.jar`, and the native libraries
  for your OS
- **slick-util.jar**, for texture loading
- Apache NetBeans (the project is a NetBeans Ant project)

> **Apple Silicon Macs:** LWJGL 2's macOS natives are Intel-only, so you
> need an **x64** JDK (for example, Eclipse Temurin's macOS *Intel*
> build), which runs through Rosetta. An ARM (aarch64) JDK fails with an
> `UnsatisfiedLinkError` about a missing compatible architecture.

## Setup (NetBeans)

1. Clone the repository and open it in NetBeans.
2. **Project Properties → Libraries:**
   - Set **Java Platform** to your JDK (x64 on Apple Silicon).
   - Add `lwjgl.jar`, `lwjgl_util.jar`, and `slick-util.jar` to the
     classpath.
3. **Project Properties → Run → VM Options:** point the library path at
   the natives for your OS:

   ```
   -Djava.library.path=/path/to/lwjgl-2.9.2/native/<windows|macosx|linux> --enable-native-access=ALL-UNNAMED
   ```

   Optionally add `--sun-misc-unsafe-memory-access=allow` to silence
   LWJGL 2's warnings on newer JDKs.
4. **Clean and Build**, then **Run**.

## Project Structure

| File | Purpose |
|---|---|
| `Main.java` | Creates the window and sets up OpenGL (projection, lighting, culling, textures) |
| `FPCameraController.java` | Camera, input, game loop, collision, gravity, ray casting, world generation |
| `Chunk.java` | Terrain generation, mesh building (VBOs), texture coordinates, collision queries |
| `Block.java` | Block types and their IDs |
| `SimplexNoise.java`, `SimplexNoise_octave.java` | Noise used for terrain generation |
| `GUI.java`, `UIElement.java`, `Button.java`, `SaveFileSlot.java` | Save/load menu UI |
| `ButtonAction.java`, `SaveAction.java`, `LoadAction.java`, `SelectAction.java` | Actions for the menu buttons |
| `terrain.png` | Texture atlas |

## License

GNU General Public License v3.0. See [LICENSE](LICENSE).