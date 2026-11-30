package VoxelWorldPackage;

/***************************************************************
* file: FPCameraController.java
* authors: Isabeau Cantoran, Kian Naderi, Jacob Carrasco. (The Farklers)
* class: CS 4450.01 - Computer Graphics
*
* assignment: Check Point 2
* date last modified: 11/30/2026
*
* purpose: Provide camera control to the user, along with the render() method that displays to the screen.
* It not only handles the mechanical shifting of the pitch and yaw, but also handles keyboard inputs
*
****************************************************************
/*

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import VoxelWorldPackage.Vector3Float;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import static org.lwjgl.opengl.GL11.*;
import org.lwjgl.Sys;

import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;

import org.lwjgl.opengl.GL11;

/**
 *
 * @author Fur4l
 */
public class FPCameraController 
{
    //3d vector to store the camera's position in
    private Vector3f position = null;
    private Vector3f lPosition = null;
    //the rotation around the Y axis of the camera
    private float yaw = 0.0f;
    //the rotation around the X axis of the camera
    private float pitch = 0.0f;
    private Vector3Float me;
    private final int WORLD_SIZE = 2;
    private boolean guiVisible = false;
    private GUI g;
    
    private Chunk testChunk;
    List<Chunk> listOfChunks = new ArrayList<>();
    
    private Random r = new Random();
    private int randomSeed = r.nextInt();
    
    private int terrainFlag = 0;
    
    // Physics settings (1 block = 2 units)
    private static final float EYE_HEIGHT = 3.2f;    // eyes are 1.6 blocks above the feet
    private static final float RADIUS = 0.6f;        // half the player's width
    private static final float GRAVITY = 0.04f;      // per frame (game runs at 60 fps)
    private static final float JUMP_SPEED = 0.45f;   // about a 1-block jump
    private static final float MAX_FALL = 1.0f;      // terminal velocity, keeps player from skipping through blocks
    
    // Physics state
    private boolean gravityEnabled = false;
    private float verticalVelocity = 0f;    // positive = moving up
    private boolean onGround = false;
    // world-space center of the generated world
    private float spawnX = 0;
    private float spawnZ = 0;
    
    // Ray casting (block picking)
    private static final float REACH = 5f;  // how far the player can reach, in blocks
    private int gridOriginX = 0;
    private int gridOriginZ = 0;    // where the world's block grid starts
    
    private boolean hasTarget = false;  // is the ray hitting a block
    // grid cell of the block being looked at
    private int hitX;
    private int hitY;
    private int hitZ;
    // empty cell just before it (where a new block goes)
    private int previousX;
    private int previousY;
    private int previousZ;
    
    //It would be great if we could automate this!
    // Block types the player can place, cycled with the scroll wheel
    private final Block.BlockType[] placeable = 
    {

        
        Block.BlockType.BlockType_Grass,
        Block.BlockType.BlockType_Dirt,
        Block.BlockType.BlockType_Stone,
        Block.BlockType.BlockType_Sand,
        Block.BlockType.BlockType_DeepStone,
        Block.BlockType.BlockType_Flurp,
        Block.BlockType.BlockType_OxygenOre,
        Block.BlockType.BlockType_Skull,
        Block.BlockType.BlockType_SpongeFungus,
        Block.BlockType.BlockType_AlienStone,
        Block.BlockType.BlockType_MrFarkle,
        Block.BlockType.BlockType_Debug,
        Block.BlockType.BlockType_AlienStonePeak,
    };
    
    private int heldIndex = 1;  // start with dirt
    
    //Method: FPCameraController
    //Purpose: Initializes a camera position within 3D world coordinates
    public FPCameraController(float x, float y, float z)
    {
        //instantiate position Vector3f to the x y z params.
        position = new Vector3f(x, y, z);
        lPosition = new Vector3f(x,y,z);
        lPosition.x = 0f;
        lPosition.y = 15f;
        lPosition.z = 0f;
        
        g = new GUI(this);
    }
    
    //Method: yaw
    //Purpose: Increment the camera's current yaw rotation by a spesific amount
    public void yaw(float amount)
    {
        //increment the yaw by the amount param
        yaw += amount;
    }
    //Method: pitch
    //Purpose: Increment the pitch by a spesific amount
    public void pitch(float amount)
    {
        //increment the pitch by the amount param
        pitch -= amount;
    }
    
    //Method: moveUp
    //Purpose: Moves the camera up relative to it's yaw
    public void moveUp(float distance)
    {
        position.y -= distance;
        //updateLight(0, -distance, 0);
    }
    //Method: moveDown
    //Purpose: Moves the camera down relative to its yaw
    public void moveDown(float distance)
    {
        position.y += distance;
        //updateLight(0, distance, 0);
    }
    
    //Method: walkForward
    //Purpose: moves the camera forward relative to its current yaw
    public void walkForward(float distance)
    {
        float xOffset = distance * (float)Math.sin(Math.toRadians(yaw));
        float zOffset = distance * (float)Math.cos(Math.toRadians(yaw));
        position.x -= xOffset;
        position.z += zOffset;
        updateLight(-xOffset, 0, zOffset);
    }
    
    //Method: walkBackwards
    //Purpose: moves the camera backward relative to its current yaw
    public void walkBackwards(float distance)
    {
        float xOffset = distance * (float)Math.sin(Math.toRadians(yaw));
        float zOffset = distance * (float)Math.cos(Math.toRadians(yaw));
        position.x += xOffset;
        position.z -= zOffset;
        updateLight(xOffset, 0, -zOffset);
    }
    
    //Method: strafeLeft
    //Purpose: strafes the camera left relative to its current rotation
    public void strafeLeft(float distance) 
    {        
        float xOffset = distance * (float) Math.sin(Math.toRadians(yaw - 90));
        float zOffset = distance * (float) Math.cos(Math.toRadians(yaw - 90));
        position.x -= xOffset;
        position.z += zOffset;
        updateLight(-xOffset, 0, zOffset);
    }
    
    //Method: strafeRight
    //Purpose: strafes the camera right relative to its current yaw
    public void strafeRight(float distance)
    {
        float xOffset = distance * (float)Math.sin(Math.toRadians(yaw+90));
        float zOffset = distance * (float)Math.cos(Math.toRadians(yaw+90));
        position.x -= xOffset;
        position.z += zOffset;
        updateLight(-xOffset, 0, zOffset);
    }
    
    //Method: lookThrough
    //Purpose: translates and rotate the matrix so that it looks through the camera
    //this does basically what gluLookAt() does
    public void lookThrough()
    {
        //roatate the pitch around the X axis
        glRotatef(pitch, 1.0f, 0.0f, 0.0f);
        //roatate the yaw around the Y axis
        glRotatef(yaw, 0.0f, 1.0f, 0.0f);
        //translate to the position vector's location
        glTranslatef(position.x, position.y, position.z);
        //Tranlate the position of the LIGHT
        FloatBuffer lightPosition = BufferUtils.createFloatBuffer(4);
        lightPosition.put(lPosition.x).put(lPosition.y).put(lPosition.z).put(1.0f).flip();
        glLight(GL_LIGHT0, GL_POSITION, lightPosition);
    }
    
    //Method: updateLight
    //Purpose: Moving the light along with the camera. Should be called whenever the camera moves.
    public void updateLight(float offsetX, float offsetY, float offsetZ)
    {
        FloatBuffer lightPosition = BufferUtils.createFloatBuffer(4);
        lightPosition.put(lPosition.x += offsetX).put(lPosition.y += offsetY).put(lPosition.z += offsetZ).put(1.0f).flip();
        glLight(GL_LIGHT0, GL_POSITION, lightPosition);
    }
    
    // Method: toggleGravity
    // Purpose: turns gravity on or off (collision is always on)
    public void toggleGravity() {
        gravityEnabled = !gravityEnabled;
        verticalVelocity = 0;
        
        System.out.println("Gravity: " + (gravityEnabled ? "ON" : "OFF"));
    }
    
    // Method: collides
    // Purpose: builds the player's axis-aligned bounding box (AABB) around the camera
    // and tests it against every chunk generated
    private boolean collides() {
        // lookThrough translates by +position, so the eye is at -position
        float ex = -position.x, ey = -position.y, ez = -position.z;
        float e = 0.001f;   // tiny shrink so just touching a face does not count as overlap
        
        float minX = ex - RADIUS + e;
        float minY = ey - EYE_HEIGHT + e;
        float minZ = ez - RADIUS + e;
        float maxX = ex + RADIUS - e;
        float maxY = ey + 0.2f - e;
        float maxZ = ez + RADIUS - e;
        
        for (Chunk c : listOfChunks) {
            if (c.collidesWithBox(minX, minY, minZ, maxX, maxY, maxZ)) {
                return true;
            }
        }
        
        return false;
    }
    
    // Method: resolveMove
    // Purpose: collision response - undoes the part of this frame's movement that would go
    // into a block, one axis at a time so the player slides along walls
    private void resolveMove(Vector3f before) {
        float tx = position.x;
        float ty = position.y;
        float tz = position.z;
        
        position.set(before.x, before.y, before.z);
        
        // Already stuck inside a block (e.g. after regenerating terrain): let the player move out
        if (collides()) {
            position.set(tx, ty, tz);
            
            return;
        }
        
        position.x = tx;
        
        if (collides()) {
            position.x = before.x;
        }
        
        position.z = tz;
        
        if (collides()) {
            position.z = before.z;
        }
        
        position.y = ty;
        
        if (collides()) {
            position.y = before.y;
        }
        
        // The walk methods already moved the light by the full step;
        // take back whatever part of the step collision cancelled
        updateLight(position.x - tx, 0, position.z - tz);
    }
    
    // Method: applyGravity
    // Purpose: pulls the player down each frame and stops them on solid ground
    private void applyGravity() {
        if (!gravityEnabled) {
            return;
        }
        
        verticalVelocity = Math.max(verticalVelocity - GRAVITY, -MAX_FALL);
        
        float oldY = position.y;
        
        position.y -= verticalVelocity;     // eye moves up by verticalVelocity
        
        if (collides()) {
            position.y = oldY;
            onGround = verticalVelocity < 0;    // hit something while falling = landed
            verticalVelocity = 0;
        }
        else {
            onGround = false;
        }
        
        // Fell off the world: drop back in over the middle of the world
        if (-position.y < -20) {
            float oldX = position.x;
            float oldZ = position.z;
            
            position.x = -spawnX;
            position.z = -spawnZ;
            position.y = -((int)(Chunk.CHUNK_SIZE * 0.8) + Chunk.CHUNK_SIZE * Chunk.CUBE_LENGTH + 5);
            verticalVelocity = 0;
            
            updateLight(position.x - oldX, 0, position.z - oldZ);   // keep the light with the player
        }
    }
    
    // Method: jump
    // Purpose: launches the player upward if gravity is on and they are standing on something
    private void jump() {
        if (gravityEnabled && onGround) {
            verticalVelocity = JUMP_SPEED;
            onGround = false;
        }
    }
    
    // Method: chunkForCell
    // Purpose: finds the chunk that contains a global grid cell (or null if outside the world)
    private Chunk chunkForCell(int cx, int cz) {
        int size = Chunk.CHUNK_SIZE;
        int sx = gridOriginX + Math.floorDiv(cx, size) * size * Chunk.CUBE_LENGTH;
        int sz = gridOriginZ + Math.floorDiv(cz, size) * size * Chunk.CUBE_LENGTH;
        
        for (Chunk c : listOfChunks) {
            if (c.getStartX() == sx && c.getStartZ() == sz) {
                return c;
            }
        }
        
        return null;
    }
    
    // Method: blockAtCell
    // Purpose: returns the block at a global grid cell, or null for air / outside the world
    private Block blockAtCell(int cx, int cy, int cz) {
        Chunk c = chunkForCell(cx, cz);
        
        if (c == null) {
            return null;
        }
        
        int size = Chunk.CHUNK_SIZE;
        
        return c.getBlock(Math.floorMod(cx, size), cy, Math.floorMod(cz, size));
    }
    
    // Method isSolidCell
    // Purpose: true if the ray should stop here (water does not stop it)
    private boolean isSolidCell(int cx, int cy, int cz) {
        Block b = blockAtCell(cx, cy, cz);
        
        return b != null && b.getID() != Block.BlockType.BlockType_Water.GetID();
    }
    
    // Method: castRay
    // Purpose: ray casting from the eye along the look direction.
    // Primary ray: P + t * d, with P = eye position and d = look direction.
    // Intersection: steps through the block grid one cell at a time (3D DDA)
    // and stops at the first solid cell, i.e. the smallest non-negative t.
    private void castRay() {
        hasTarget = false;
        
        int yOffset = (int) (Chunk.CHUNK_SIZE * 0.8);
        
        // Ray direction from yaw and pitch (matches lookThrough's rotations)
        double yawR = Math.toRadians(yaw);
        double pitchR = Math.toRadians(pitch);
        float dx = (float) (Math.cos(pitchR) * Math.sin(yawR));
        float dy = (float) (-Math.sin(pitchR));
        float dz = (float) (-Math.cos(pitchR) * Math.cos(yawR));
        
        // Ray origin: the eye, converted to grid units (1 unit = 1 block)
        float ox = (-position.x - gridOriginX + 1) / Chunk.CUBE_LENGTH;
        float oy = (-position.y - yOffset + 1) / Chunk.CUBE_LENGTH;
        float oz = (-position.z - gridOriginZ + Chunk.CUBE_LENGTH) / Chunk.CUBE_LENGTH;
        
        int cx = (int) Math.floor(ox);
        int cy = (int) Math.floor(oy);
        int cz = (int) Math.floor(oz);
        int stepX = dx > 0 ? 1 : -1;
        int stepY = dy > 0 ? 1 : -1;
        int stepZ = dz > 0 ? 1 : -1;
        
        // t at which the ray crosses the next grid line on each axis, and t between lines 
        float inf = Float.MAX_VALUE;
        float tDeltaX = dx != 0 ? Math.abs(1 / dx) : inf;
        float tDeltaY = dy != 0 ? Math.abs(1 / dy) : inf;
        float tDeltaZ = dz != 0 ? Math.abs(1 / dz) : inf;
        float tMaxX = dx > 0 ? (cx + 1 - ox) / dx : dx < 0 ? (ox - cx) / -dx : inf;
        float tMaxY = dy > 0 ? (cy + 1 - oy) / dy : dy < 0 ? (oy - cy) / -dy : inf;
        float tMaxZ = dz > 0 ? (cz + 1 - oz) / dz : dz < 0 ? (oz - cz) / -dz : inf;
        
        int px = cx;
        int py = cy;
        int pz = cz;
        float t = 0;
        
        while (t <= REACH) {
            if (cy >= 0 && cy < Chunk.CHUNK_SIZE && isSolidCell(cx, cy, cz)) {
                hasTarget = true;
                hitX = cx;
                hitY = cy;
                hitZ = cz;
                previousX = px;
                previousY = py;
                previousZ = pz;
                
                return;
            }
            
            px = cx;
            py = cy;
            pz = cz;
            
            // Move to whichever grid line the ray reaches first
            if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                cx += stepX;
                t = tMaxX;
                tMaxX += tDeltaX;
            } else if (tMaxY < tMaxZ) {
                cy += stepY;
                t = tMaxY;
                tMaxY += tDeltaY;
            } else {
                cz += stepZ;
                t = tMaxZ;
                tMaxZ += tDeltaZ;
            }
        }
    }
    
    // Method: breakBlock
    // Purpose: removes the targeted block (bedrock cannot be broken)
    private void breakBlock() {
        if (!hasTarget || hitY == 0) {
            return;
        }
        
        Chunk c = chunkForCell(hitX, hitZ);
        
        if (c == null) {
            return;
        }
        
        int size = Chunk.CHUNK_SIZE;
        
        c.setBlock(Math.floorMod(hitX, size), hitY, Math.floorMod(hitZ, size), null);
    }
    
    // Method: placeBlock
    // Purpose: places the held block against the face of the targeted block
    private void placeBlock() {
        if (!hasTarget || previousY < 0 || previousY >= Chunk.CHUNK_SIZE) {
            return;
        }
        
        if (isSolidCell(previousX, previousY, previousZ)) {
            return;
        }
        
        Chunk c = chunkForCell(previousX, previousZ);
        
        if (c == null) {
            return;
        }
        
        int size = Chunk.CHUNK_SIZE;
        int lx = Math.floorMod(previousX, size);
        int lz = Math.floorMod(previousZ, size);
        Block old = c.getBlock(lx, previousY, lz);  // may be water
        
        c.setBlock(lx, previousY, lz, placeable[heldIndex]);
        
        // Do not let the player place a block inside themselves 
        if (collides()) {
            c.setBlock(lx, previousY, lz, old == null ? null : Block.BlockType.BlockType_Water);
        }
    }
    
    // Method handleMouse
    // Purpose: left click = break, right click = place, scroll = change held block
    private void handleMouse() {
        while (Mouse.next()) {
            if (Mouse.getEventButtonState()) {
                if (Mouse.getEventButton() == 0) {
                    breakBlock();
                }
                if (Mouse.getEventButton() == 1) {
                    placeBlock();
                }
            }
            
            int wheel = Mouse.getEventDWheel();
            
            if (wheel != 0) {
                heldIndex = Math.floorMod(heldIndex + (wheel > 0 ? 1 : -1), placeable.length);
                
                System.out.println("Holding: " + placeable[heldIndex]);
            }
        }
    }
    
    // Method: drawTargetOutline
    // Purpose: draws a black wireframe box around the block the player is looking at 
    private void drawTargetOutline() {
        if (!hasTarget) {
            return;
        }
        
        int yOffset = (int) (Chunk.CHUNK_SIZE * 0.8);
        float g = 0.02f;    // slightly larger than the block so the lines are not hidden
        
        float x0 = gridOriginX + hitX * Chunk.CUBE_LENGTH - 1 - g;
        float x1 = x0 + 2 + 2 * g;
        float y0 = yOffset + hitY * Chunk.CUBE_LENGTH - 1 - g;
        float y1 = y0 + 2 + 2 * g;
        float z1 = gridOriginZ + hitZ * Chunk.CUBE_LENGTH + g;
        float z0 = z1 - 2 -2 * g;
        
        glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT | GL_LINE_BIT);
        glDisable(GL_TEXTURE_2D);
        glDisable(GL_LIGHTING);
        glDisable(GL_CULL_FACE);
        glColor3f(0f, 0f, 0f);
        glLineWidth(2f);
        
        glBegin(GL_LINES);
        // bottom sqaure
        glVertex3f(x0, y0, z0); glVertex3f(x1, y0, z0);
        glVertex3f(x1, y0, z0); glVertex3f(x1, y0, z1);
        glVertex3f(x1, y0, z1); glVertex3f(x0, y0, z1);
        glVertex3f(x0, y0, z1); glVertex3f(x0, y0, z0);
        
        // top sqaure
        glVertex3f(x0, y1, z0); glVertex3f(x1, y1, z0);
        glVertex3f(x1, y1, z0); glVertex3f(x1, y1, z1);
        glVertex3f(x1, y1, z1); glVertex3f(x0, y1, z1);
        glVertex3f(x0, y1, z1); glVertex3f(x0, y1, z0);
        
        // vertical edges
        glVertex3f(x0, y0, z0); glVertex3f(x0, y1, z0);
        glVertex3f(x1, y0, z0); glVertex3f(x1, y1, z0);
        glVertex3f(x1, y0, z1); glVertex3f(x1, y1, z1);
        glVertex3f(x0, y0, z1); glVertex3f(x0, y1, z1);
        
        glEnd();
        
        glPopAttrib();
    }
    
    //Method: gameLoop
    //Purpose: loops until the program is closed, handle all keybaord inputs and translate them 
    // into movement in world space.
    public void gameLoop()
    {
        //FPCameraController camera = new FPCameraController(0, 0, -5);
        // theres already a camera in main except its called fp, having camera in here makes a second one
        float dx = 0.0f;
        float dy = 0.0f;
        float dt = 0.0f; //length of frame
        float lastTime = 0.0f; // when the last frame was
        long time = 0;
        float mouseSensitivity = 0.09f;
        float movementSpeed = .35f;
        //hide the mouse
        Mouse.setGrabbed(true);
        int chunkOffset = Chunk.CHUNK_SIZE;
        
        
        testChunk = new Chunk(0, 0, 0, randomSeed, terrainFlag);
        g.setSavedSeed(randomSeed);
        
        //Creating algorithm for a square of chunks
        //The square should be SIZE distance away from where the player is (center of the square)
        //SIZE distance north, south, east, west, and along the diagonals
        generateWorld();
        
        while (!Display.isCloseRequested() &&
        !Keyboard.isKeyDown(Keyboard.KEY_ESCAPE))
        {
            time = Sys.getTime();
            lastTime = time;
            if (!guiVisible) 
            {
                // remember where player was located before moving, for collision
                Vector3f before = new Vector3f(position.x, position.y, position.z);
                
                //distance in mouse movement
                //from the last getDX() call.
                dx = Mouse.getDX();
                //distance in mouse movement
                //from the last getDY() call.
                dy = Mouse.getDY();

                this.yaw(dx * mouseSensitivity);
                this.pitch(dy * mouseSensitivity); 
                //when passing in the distance to move
                //we times the movementSpeed with dt this is a time scale
                //so if its a slow frame u move more then a fast frame
                //so on a slow computer you move just as fast as on a fast computer
                //REPLACE WITH A SWITCH CASE??? Jeez
                if (Keyboard.isKeyDown(Keyboard.KEY_W))//move forward
                {
                    this.walkForward(movementSpeed);
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_S))//move backwards
                {
                    this.walkBackwards(movementSpeed);
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_A))//strafe left 
                {
                    this.strafeLeft(movementSpeed);
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_D))//strafe right 
                {
                    this.strafeRight(movementSpeed);
                }
                // with gravity on, Space jumps and Shift does nothing;
                // with gravity off, Space/Shift fly up/down
                if (gravityEnabled) {
                    if (Keyboard.isKeyDown(Keyboard.KEY_SPACE)) {   // jump
                        this.jump();
                    }
                } else {
                    if (Keyboard.isKeyDown(Keyboard.KEY_SPACE))//move up 
                    {
                        this.moveUp(movementSpeed);
                    }
                    if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) 
                    {
                        this.moveDown(movementSpeed);
                    }
                }
                if (Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))
                {
                    movementSpeed = .70f;
                }
                else
                {
                    movementSpeed = .35f;
                }
                // gravity only runs when toggled on by player
                this.resolveMove(before);
                this.applyGravity();
                
                this.castRay();     // find the block being looked at
                this.handleMouse(); // break / place / scroll
                
                //Controls which terrain generation we're working with
                //Should only swap/regenerate if we're not alread in the current type
                if(Keyboard.isKeyDown(Keyboard.KEY_0))
                {
                    if(!(terrainFlag == 0))
                    {
                        terrainFlag = 0;
                        generateWorld();
                    }

                }
                if(Keyboard.isKeyDown(Keyboard.KEY_1))
                {
                    if(!(terrainFlag == 1))
                    {
                        terrainFlag = 1;
                        generateWorld();
                    }
                }
                //Regenerate seed to show off terrain generation
                //DEBUG TOOL
                if(Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && 
                        Keyboard.isKeyDown(Keyboard.KEY_EQUALS))
                {
                  randomSeed = r.nextInt();
                  generateWorld();
                }
            }      
            
            while (Keyboard.next()) {
                // Check if the event is a key press (not a release)
                if (Keyboard.getEventKeyState()) {
                    int key = Keyboard.getEventKey();

                    if (key == Keyboard.KEY_TAB) {
                        if (!g.getBuildComplete() && !guiVisible)
                        {
                            guiVisible = true;
                            Mouse.setGrabbed(false);
                            g.buildGUI();                  
                        } else if (g.getBuildComplete() && guiVisible) {
                            guiVisible = false;
                            Mouse.setGrabbed(true);
                            g.destroyGUI();
                        }
                        System.out.println("Toggle is now: " + guiVisible);
                    }
                    
                    // G toggles gravity (only while the GUI is closed)
                    if (key == Keyboard.KEY_G && !guiVisible) {
                        toggleGravity();
                    }
                }
            }   
            
            //set the modelview matrix back to the identity
            glLoadIdentity();
            //look through the camera before you draw anything
            this.lookThrough();
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            //you would draw your scene here.
            render();
            
            if (guiVisible) {
                g.renderGUI();
            } 
            //draw the buffer to the screen
            Display.update();
            Display.sync(60);
            //movementSpeed = .35f;
        }
            Display.destroy();
        
    }
        
    
    //Method: Render
    //Purpose: Draw out graphics into world space, creating the world for exploration
    private void render() 
    {
        //System.out.println(randomSeed);
        
        try
        {
            //testChunk.render();
            for(Chunk c : listOfChunks)
            {
                c.render();
            }
            
            if (!guiVisible) {
                drawTargetOutline();
            }
        }catch(Exception e){e.printStackTrace();}
    }
    
    private void generateWorld() {
        for (Chunk c : listOfChunks) {
            c.cleanup();
        }
        listOfChunks.clear();
        
        // The player's actual world position is -position
        int originX = (int) -position.x;
        int originZ = (int) -position.z;
        
        for (int i = -WORLD_SIZE; i <= WORLD_SIZE; i++) {
            for (int j = -WORLD_SIZE; j <= WORLD_SIZE; j++) {
                int chunkOffsetX = Chunk.CHUNK_SIZE * (2 * i);
                int chunkOffsetZ = Chunk.CHUNK_SIZE * (2 * j);
                
                listOfChunks.add(new Chunk(originX + chunkOffsetX, 0, originZ + chunkOffsetZ, randomSeed, terrainFlag));
            }
        }
        
        // Center of the middle chunk, used for respawning
        spawnX = originX + Chunk.CHUNK_SIZE - 1;
        spawnZ = originZ + Chunk.CHUNK_SIZE - 1;
        
        gridOriginX = originX;
        gridOriginZ = originZ;
    }

    
    public void updateSeed(int newSeed) {
        randomSeed = newSeed;
        g.setSavedSeed(newSeed);
        guiVisible = false;
        generateWorld();
    }   
}

