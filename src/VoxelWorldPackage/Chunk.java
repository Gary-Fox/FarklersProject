/***************************************************************
* file: Chunk.java
* authors: Isabeau Cantoran, Kian Naderi, Jacob Carrasco. (The Farklers)
* class: CS 4450.01 - Computer Graphics
*
* assignment: Check Point 2
* date last modified: 11/30/2026
*
* purpose: Builds a Chunk object out of Blocks by inserting the geometry data into the GLBuffer,
* including position and color. 
*
****************************************************************
/*

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package VoxelWorldPackage;

import java.nio.FloatBuffer;
import java.util.Random;
import org.lwjgl.BufferUtils;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import org.newdawn.slick.opengl.Texture;
import org.newdawn.slick.opengl.TextureLoader;
import org.newdawn.slick.util.ResourceLoader;

public class Chunk {
    static final int CHUNK_SIZE = 30;
    static final int CUBE_LENGTH = 2;
    private Block[][][] Blocks;
    
    private int VBOVertexHandle;
    private int VBOColorHandle;
    private int StartX, StartY, StartZ;
    
    private int VBOTextureHandle;
    private Texture texture;
    
    // Terrain settings (tweak these to change the look)
    private static final int SEA_LEVEL = CHUNK_SIZE / 3;
    private static final int SEED = 1234;   // fixed seed = same world every run
    private int blockCount = 0; // number of blocks actually drawn
    private Random r = new Random();
    

    // Method: render
    // Purpose: renders the data in the buffer to the screen
    public void render() {
        glPushMatrix();
    
        // Enable the client states so OpenGL processes pointer data
        glEnableClientState(GL_VERTEX_ARRAY);
        glEnableClientState(GL_COLOR_ARRAY);
        glEnableClientState(GL_TEXTURE_COORD_ARRAY);

        // Bind and point to your data
        glBindBuffer(GL_ARRAY_BUFFER, VBOVertexHandle);
        glVertexPointer(3, GL_FLOAT, 0, 0L);

        glBindBuffer(GL_ARRAY_BUFFER, VBOColorHandle);
        glColorPointer(3, GL_FLOAT, 0, 0L);
        
        glBindBuffer(GL_ARRAY_BUFFER, VBOTextureHandle);
        // glBindTexture(GL_TEXTURE_2D, 1);
        texture.bind();
        glTexCoordPointer(2, GL_FLOAT,0,0L);

        // Draw the quads
        glDrawArrays(GL_QUADS, 0, blockCount * 24);

        // Disable client states to keep OpenGL state clean
        glDisableClientState(GL_COLOR_ARRAY);
        glDisableClientState(GL_VERTEX_ARRAY);
        glDisableClientState(GL_TEXTURE_COORD_ARRAY);
        
        glPopMatrix();
    }
    
    // Method: rebuildMesh
    // Purpose: fills the buffer with the Block data
    public void rebuildMesh(float startX, float startY, float startZ) 
    {

        FloatBuffer VertexPositionData = BufferUtils.createFloatBuffer((CHUNK_SIZE * CHUNK_SIZE * CHUNK_SIZE) * 6 * 12);
        FloatBuffer VertexColorData = BufferUtils.createFloatBuffer((CHUNK_SIZE* CHUNK_SIZE * CHUNK_SIZE) * 6 * 12);
        
        // Important if we change base.png
        FloatBuffer VertexTextureData = BufferUtils.createFloatBuffer((CHUNK_SIZE * CHUNK_SIZE * CHUNK_SIZE) * 6 * 12);
        
        blockCount = 0;
        
        for (int x = 0; x < CHUNK_SIZE; x++) {
            for (int z = 0; z < CHUNK_SIZE; z++) {
                for (int y = 0; y < CHUNK_SIZE; y++) {
                    Block b = Blocks[x][y][z];
                    if (b == null) continue;    // air: nothing to draw
                    
                    VertexPositionData.put(createCube(
                            startX + x * CUBE_LENGTH,
                            y * CUBE_LENGTH + (int) (CHUNK_SIZE * .8),
                            startZ + z * CUBE_LENGTH));
                    VertexColorData.put(createCubeVertexCol(getCubeColor(b)));
                    VertexTextureData.put(createTexCube(0f, 0f, b));
                    blockCount++;
                }
            }
        }
        
        VertexColorData.flip();
        VertexPositionData.flip();
        VertexTextureData.flip();
        
        glBindBuffer(GL_ARRAY_BUFFER, VBOVertexHandle);
        glBufferData(GL_ARRAY_BUFFER, VertexPositionData, GL_STATIC_DRAW);
    
        //glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindBuffer(GL_ARRAY_BUFFER, VBOColorHandle);
        glBufferData(GL_ARRAY_BUFFER, VertexColorData, GL_STATIC_DRAW); 
        //glBindBuffer(GL_ARRAY_BUFFER, 0);
        
        glBindBuffer(GL_ARRAY_BUFFER, VBOTextureHandle);
        glBufferData(GL_ARRAY_BUFFER, VertexTextureData, GL_STATIC_DRAW);
        //glBindBuffer(GL_ARRAY_BUFFER, 0);
    }
    
    // Method: createCubeVertexCol
    // Purpose: builds the color for each face from the color corresponding to BlockType
    private float[] createCubeVertexCol(float[][] faceColors) {
        float[] cubeColors = new float[6 * 4 * 3]; // 72 total floats [2]
        int index = 0;

        // Loop through each of the 6 faces
        for (int face = 0; face < 6; face++) {
            // Each face has 4 vertices 
            for (int vertex = 0; vertex < 4; vertex++) {
                cubeColors[index++] = faceColors[face][0]; // Red Component
                cubeColors[index++] = faceColors[face][1]; // Green Component
                cubeColors[index++] = faceColors[face][2]; // Blue Component
            }
        }
        return cubeColors;
    }

    // Method: createCube
    // Purpose: builds the vertex data for a cube
    public static float[] createCube(float x, float y, float z) {
        float offset = CUBE_LENGTH / 2.0f;
        
        return new float [] {
            // TOP QUAD
            x + offset, y + offset, z,
            x - offset, y + offset, z,
            x - offset, y + offset, z - CUBE_LENGTH,
            x + offset, y + offset, z - CUBE_LENGTH,
            // BOTTOM QUAD
            x + offset, y - offset, z - CUBE_LENGTH,
            x - offset, y - offset, z - CUBE_LENGTH,
            x - offset, y - offset, z,
            x + offset, y - offset, z,
            // FRONT QUAD
            x + offset, y + offset, z - CUBE_LENGTH,
            x - offset, y + offset, z - CUBE_LENGTH,
            x - offset, y - offset, z - CUBE_LENGTH,
            x + offset, y - offset, z - CUBE_LENGTH,
            // BACK QUAD
            x + offset, y - offset, z,
            x - offset, y - offset, z,
            x - offset, y + offset, z,
            x + offset, y + offset, z,
            // LEFT QUAD
            x - offset, y + offset, z - CUBE_LENGTH,
            x - offset, y + offset, z,
            x - offset, y - offset, z,
            x - offset, y - offset, z - CUBE_LENGTH,
            // RIGHT QUAD
            x + offset, y + offset, z,
            x + offset, y + offset, z - CUBE_LENGTH,
            x + offset, y - offset, z - CUBE_LENGTH,
            x + offset, y - offset, z 
        };
    }
    
    // TODO: rework to get texture mapping working
    private float[][] getCubeColor(Block block) {
//        if (block == null) {
//        // Fallback default colors if block is null
//        return new float[][] {
//            {1, 1, 1}, {1, 1, 1}, {1, 1, 1}, {1, 1, 1}, {1, 1, 1}, {1, 1, 1}
//        };
//    }

        float[][] white = {
            {1, 1, 1}, {1, 1, 1}, {1, 1, 1},
            {1, 1, 1}, {1, 1, 1}, {1, 1, 1}
        };
        if (block == null) return white;
        
        switch (block.getID()) {
            case 6: return new float[][] {
                {1f, 0f, 0f}, // Top: Red
                {0f, 1f, 0f}, // Bottom: Green
                {0f, 0f, 1f}, // Front: Blue
                {1f, 1f, 0f}, // Back: Yellow
                {1f, 0f, 1f}, // Left: Magenta
                {0f, 1f, 1f}  // Right: Cyan
            };
            default: return white;  
        }
    }
       
    public static float[] createTexCube(float x, float y, Block block) {
        float offset = (1024f/16)/1024f;
        
        // TODO: we need cases for every block we want to texture
        switch (block.getID()) {
            // Sand - tile (2,1)
            case 1:
                return new float[] {
                    // BOTTOM QUAD(DOWN=+Y)
                    x + offset*3, y + offset*2,
                    x + offset*2, y + offset*2,
                    x + offset*2, y + offset*1,
                    x + offset*3, y + offset*1,
                    // TOP!
                    x + offset*3, y + offset*2,
                    x + offset*2, y + offset*2,
                    x + offset*2, y + offset*1,
                    x + offset*3, y + offset*1,
                    // FRONT QUAD
                    x + offset*2, y + offset*1,
                    x + offset*3, y + offset*1,
                    x + offset*3, y + offset*2,
                    x + offset*2, y + offset*2,
                    // BACK QUAD
                    x + offset*3, y + offset*2,
                    x + offset*2, y + offset*2,
                    x + offset*2, y + offset*1,
                    x + offset*3, y + offset*1,
                    // LEFT QUAD
                    x + offset*2, y + offset*1,
                    x + offset*3, y + offset*1,
                    x + offset*3, y + offset*2,
                    x + offset*2, y + offset*2,
                    // RIGHT QUAD
                    x + offset*2, y + offset*1,
                    x + offset*3, y + offset*1,
                    x + offset*3, y + offset*2,
                    x + offset*2, y + offset*2};
            // Water - tile (15, 12)
            case 2:
                return new float[] {
                    // BOTTOM QUAD(DOWN=+Y)
                    x + offset*16, y + offset*13,
                    x + offset*15, y + offset*13,
                    x + offset*15, y + offset*12,
                    x + offset*16, y + offset*12,
                    // TOP!
                    x + offset*16, y + offset*13,
                    x + offset*15, y + offset*13,
                    x + offset*15, y + offset*12,
                    x + offset*16, y + offset*12,
                    // FRONT QUAD
                    x + offset*15, y + offset*12,
                    x + offset*16, y + offset*12,
                    x + offset*16, y + offset*13,
                    x + offset*15, y + offset*13,
                    // BACK QUAD
                    x + offset*16, y + offset*13,
                    x + offset*15, y + offset*13,
                    x + offset*15, y + offset*12,
                    x + offset*16, y + offset*12,
                    // LEFT QUAD
                    x + offset*15, y + offset*12,
                    x + offset*16, y + offset*12,
                    x + offset*16, y + offset*13,
                    x + offset*15, y + offset*13,
                    // RIGHT QUAD
                    x + offset*15, y + offset*12,
                    x + offset*16, y + offset*12,
                    x + offset*16, y + offset*13,
                    x + offset*15, y + offset*13};
            // Dirt - tile (2, 0)
            case 3:
                return new float[] {
                    // BOTTOM QUAD(DOWN=+Y)
                    x + offset*3, y + offset*1,
                    x + offset*2, y + offset*1,
                    x + offset*2, y + offset*0,
                    x + offset*3, y + offset*0,
                    // TOP!
                    x + offset*3, y + offset*1,
                    x + offset*2, y + offset*1,
                    x + offset*2, y + offset*0,
                    x + offset*3, y + offset*0,
                    // FRONT QUAD
                    x + offset*2, y + offset*0,
                    x + offset*3, y + offset*0,
                    x + offset*3, y + offset*1,
                    x + offset*2, y + offset*1,
                    // BACK QUAD
                    x + offset*3, y + offset*1,
                    x + offset*2, y + offset*1,
                    x + offset*2, y + offset*0,
                    x + offset*3, y + offset*0,
                    // LEFT QUAD
                    x + offset*2, y + offset*0,
                    x + offset*3, y + offset*0,
                    x + offset*3, y + offset*1,
                    x + offset*2, y + offset*1,
                    // RIGHT QUAD
                    x + offset*2, y + offset*0,
                    x + offset*3, y + offset*0,
                    x + offset*3, y + offset*1,
                    x + offset*2, y + offset*1};
            // Stone - (tile 1,0)
            case 4:
                return new float[] {
                    // BOTTOM QUAD(DOWN=+Y)
                    x + offset*2, y + offset*1,
                    x + offset*1, y + offset*1,
                    x + offset*1, y + offset*0,
                    x + offset*2, y + offset*0,
                    // TOP!
                    x + offset*2, y + offset*1,
                    x + offset*1, y + offset*1,
                    x + offset*1, y + offset*0,
                    x + offset*2, y + offset*0,
                    // FRONT QUAD
                    x + offset*1, y + offset*0,
                    x + offset*2, y + offset*0,
                    x + offset*2, y + offset*1,
                    x + offset*1, y + offset*1,
                    // BACK QUAD
                    x + offset*2, y + offset*1,
                    x + offset*1, y + offset*1,
                    x + offset*1, y + offset*0,
                    x + offset*2, y + offset*0,
                    // LEFT QUAD
                    x + offset*1, y + offset*0,
                    x + offset*2, y + offset*0,
                    x + offset*2, y + offset*1,
                    x + offset*1, y + offset*1,
                    // RIGHT QUAD
                    x + offset*1, y + offset*0,
                    x + offset*2, y + offset*0,
                    x + offset*2, y + offset*1,
                    x + offset*1, y + offset*1};
            // Bedrock - tile (1,1)
            case 5:
                return new float[] {
                    // BOTTOM QUAD(DOWN=+Y)
                    x + offset*2, y + offset*2,
                    x + offset*1, y + offset*2,
                    x + offset*1, y + offset*1,
                    x + offset*2, y + offset*1,
                    // TOP!
                    x + offset*2, y + offset*2,
                    x + offset*1, y + offset*2,
                    x + offset*1, y + offset*1,
                    x + offset*2, y + offset*1,
                    // FRONT QUAD
                    x + offset*1, y + offset*1,
                    x + offset*2, y + offset*1,
                    x + offset*2, y + offset*2,
                    x + offset*1, y + offset*2,
                    // BACK QUAD
                    x + offset*2, y + offset*2,
                    x + offset*1, y + offset*2,
                    x + offset*1, y + offset*1,
                    x + offset*2, y + offset*1,
                    // LEFT QUAD
                    x + offset*1, y + offset*1,
                    x + offset*2, y + offset*1,
                    x + offset*2, y + offset*2,
                    x + offset*1, y + offset*2,
                    // RIGHT QUAD
                    x + offset*1, y + offset*1,
                    x + offset*2, y + offset*1,
                    x + offset*2, y + offset*2,
                    x + offset*1, y + offset*2};
            //Deepstone (4, 13)
            case 6:
                return new float[]
                {
                     // BOTTOM QUAD(DOWN=+Y)
                    x + offset*5, y + offset*14,
                    x + offset*4, y + offset*14,
                    x + offset*4, y + offset*13,
                    x + offset*5, y + offset*13,
                    // TOP!
                    x + offset*5, y + offset*14,
                    x + offset*4, y + offset*14,
                    x + offset*4, y + offset*13,
                    x + offset*5, y + offset*13,
                    // FRONT QUAD
                    x + offset*4, y + offset*13,
                    x + offset*5, y + offset*13,
                    x + offset*5, y + offset*14,
                    x + offset*4, y + offset*14,
                    // BACK QUAD
                    x + offset*5, y + offset*14,
                    x + offset*4, y + offset*14,
                    x + offset*4, y + offset*13,
                    x + offset*5, y + offset*13,
                    // LEFT QUAD
                    x + offset*4, y + offset*13,
                    x + offset*5, y + offset*13,
                    x + offset*5, y + offset*14,
                    x + offset*4, y + offset*14,
                    // RIGHT QUAD
                    x + offset*4, y + offset*13,
                    x + offset*5, y + offset*13,
                    x + offset*5, y + offset*14,
                    x + offset*4, y + offset*14
                };
            //Flurp (5, 12)
            case 7:
                return new float[]
                {
                     // BOTTOM QUAD(DOWN=+Y)
                    x + offset*6, y + offset*13,
                    x + offset*5, y + offset*13,
                    x + offset*5, y + offset*12,
                    x + offset*6, y + offset*12,
                    // TOP!
                    x + offset*6, y + offset*13,
                    x + offset*5, y + offset*13,
                    x + offset*5, y + offset*12,
                    x + offset*6, y + offset*12,
                    // FRONT QUAD
                    x + offset*5, y + offset*12,
                    x + offset*6, y + offset*12,
                    x + offset*6, y + offset*13,
                    x + offset*5, y + offset*13,
                    // BACK QUAD
                    x + offset*6, y + offset*13,
                    x + offset*5, y + offset*13,
                    x + offset*5, y + offset*12,
                    x + offset*6, y + offset*12,
                    // LEFT QUAD
                    x + offset*5, y + offset*12,
                    x + offset*6, y + offset*12,
                    x + offset*6, y + offset*13,
                    x + offset*5, y + offset*13,
                    // RIGHT QUAD
                    x + offset*5, y + offset*12,
                    x + offset*6, y + offset*12,
                    x + offset*6, y + offset*13,
                    x + offset*5, y + offset*13
                };
            //Oxygen Ore (4, 12)
            case 8:
                return new float[]
                {
                     // BOTTOM QUAD(DOWN=+Y)
                    x + offset*5, y + offset*13,
                    x + offset*4, y + offset*13,
                    x + offset*4, y + offset*12,
                    x + offset*5, y + offset*12,
                    // TOP!
                    x + offset*5, y + offset*13,
                    x + offset*4, y + offset*13,
                    x + offset*4, y + offset*12,
                    x + offset*5, y + offset*12,
                    // FRONT QUAD
                    x + offset*4, y + offset*12,
                    x + offset*5, y + offset*12,
                    x + offset*5, y + offset*13,
                    x + offset*4, y + offset*13,
                    // BACK QUAD
                    x + offset*5, y + offset*13,
                    x + offset*4, y + offset*13,
                    x + offset*4, y + offset*12,
                    x + offset*5, y + offset*12,
                    // LEFT QUAD
                    x + offset*4, y + offset*12,
                    x + offset*5, y + offset*12,
                    x + offset*5, y + offset*13,
                    x + offset*4, y + offset*13,
                    // RIGHT QUAD
                    x + offset*4, y + offset*12,
                    x + offset*5, y + offset*12,
                    x + offset*5, y + offset*13,
                    x + offset*4, y + offset*13
                };
            //Skull front(9, 12) sides/Bottom(7, 12) top(8, 12)
            // I was gonna use the pumpkin face at (6, 12), but I liked the three dots better
            case 9:
                return new float[]
                {
                    // TOP!
                    x + offset*9, y + offset*13,
                    x + offset*8, y + offset*13,
                    x + offset*8, y + offset*12,
                    x + offset*9, y + offset*12,
                    
                     // BOTTOM QUAD(DOWN=+Y)
                     x + offset*8, y + offset*13,
                    x + offset*7, y + offset*13,
                    x + offset*7, y + offset*12,
                    x + offset*8, y + offset*12,
                    
                    // FRONT QUAD
                    x + offset*9, y + offset*13,
                    x + offset*10, y + offset*13,
                    x + offset*10, y + offset*12,
                    x + offset*9, y + offset*12,
                    
                    // BACK QUAD
                    x + offset*8, y + offset*13,
                    x + offset*7, y + offset*13,
                    x + offset*7, y + offset*12,
                    x + offset*8, y + offset*12,
                    // LEFT QUAD
                    x + offset*7, y + offset*12,
                    x + offset*8, y + offset*12,
                    x + offset*8, y + offset*13,
                    x + offset*7, y + offset*13,
                    // RIGHT QUAD
                    x + offset*7, y + offset*12,
                    x + offset*8, y + offset*12,
                    x + offset*8, y + offset*13,
                    x + offset*7, y + offset*13
                };                
            //SpongeFungus (6, 13)
            case 10:
                return new float[]
                {
                     // BOTTOM QUAD(DOWN=+Y)
                    x + offset*7, y + offset*14,
                    x + offset*6, y + offset*14,
                    x + offset*6, y + offset*13,
                    x + offset*7, y + offset*13,
                    // TOP!
                    x + offset*7, y + offset*14,
                    x + offset*6, y + offset*14,
                    x + offset*6, y + offset*13,
                    x + offset*7, y + offset*13,
                    // FRONT QUAD
                    x + offset*6, y + offset*13,
                    x + offset*7, y + offset*13,
                    x + offset*7, y + offset*14,
                    x + offset*6, y + offset*14,
                    // BACK QUAD
                    x + offset*7, y + offset*14,
                    x + offset*6, y + offset*14,
                    x + offset*6, y + offset*13,
                    x + offset*7, y + offset*13,
                    // LEFT QUAD
                    x + offset*6, y + offset*13,
                    x + offset*7, y + offset*13,
                    x + offset*7, y + offset*14,
                    x + offset*6, y + offset*14,
                    // RIGHT QUAD
                    x + offset*6, y + offset*13,
                    x + offset*7, y + offset*13,
                    x + offset*7, y + offset*14,
                    x + offset*6, y + offset*14
                };                
            //AlienStone (5, 13)
            case 11:
                return new float[]
                {
                     // BOTTOM QUAD(DOWN=+Y)
                    x + offset*6, y + offset*14,
                    x + offset*5, y + offset*14,
                    x + offset*5, y + offset*13,
                    x + offset*6, y + offset*13,
                    // TOP!
                    x + offset*6, y + offset*14,
                    x + offset*5, y + offset*14,
                    x + offset*5, y + offset*13,
                    x + offset*6, y + offset*13,
                    // FRONT QUAD
                    x + offset*5, y + offset*13,
                    x + offset*6, y + offset*13,
                    x + offset*6, y + offset*14,
                    x + offset*5, y + offset*14,
                    // BACK QUAD
                    x + offset*6, y + offset*14,
                    x + offset*5, y + offset*14,
                    x + offset*5, y + offset*13,
                    x + offset*6, y + offset*13,
                    // LEFT QUAD
                    x + offset*5, y + offset*13,
                    x + offset*6, y + offset*13,
                    x + offset*6, y + offset*14,
                    x + offset*5, y + offset*14,
                    // RIGHT QUAD
                    x + offset*5, y + offset*13,
                    x + offset*6, y + offset*13,
                    x + offset*6, y + offset*14,
                    x + offset*5, y + offset*14
                };            
            //MrFarkle (8, 13)
            case 12:
                return new float[]
                {
                     // BOTTOM QUAD(DOWN=+Y)
                    x + offset*9, y + offset*14,
                    x + offset*8, y + offset*14,
                    x + offset*8, y + offset*13,
                    x + offset*9, y + offset*13,
                    // TOP!
                    x + offset*9, y + offset*14,
                    x + offset*8, y + offset*14,
                    x + offset*8, y + offset*13,
                    x + offset*9, y + offset*13,
                    // FRONT QUAD
                    x + offset*8, y + offset*13,
                    x + offset*9, y + offset*13,
                    x + offset*9, y + offset*14,
                    x + offset*8, y + offset*14,
                    // BACK QUAD
                    x + offset*9, y + offset*14,
                    x + offset*8, y + offset*14,
                    x + offset*8, y + offset*13,
                    x + offset*9, y + offset*13,
                    // LEFT QUAD
                    x + offset*8, y + offset*13,
                    x + offset*9, y + offset*13,
                    x + offset*9, y + offset*14,
                    x + offset*8, y + offset*14,
                    // RIGHT QUAD
                    x + offset*8, y + offset*13,
                    x + offset*9, y + offset*13,
                    x + offset*9, y + offset*14,
                    x + offset*8, y + offset*14
                };
            //debug Sides(7, 13)  Top and bottom (7, 14)
            case 13:
                return new float[]
                {
                     // BOTTOM QUAD(DOWN=+Y)
                    x + offset*8, y + offset*15,
                    x + offset*7, y + offset*15,
                    x + offset*7, y + offset*14,
                    x + offset*8, y + offset*14,
                    // TOP!
                    x + offset*8, y + offset*15,
                    x + offset*7, y + offset*15,
                    x + offset*7, y + offset*14,
                    x + offset*8, y + offset*14,
                    // FRONT QUAD
                    x + offset*7, y + offset*13,
                    x + offset*8, y + offset*13,
                    x + offset*8, y + offset*14,
                    x + offset*7, y + offset*14,
                    // BACK QUAD
                    x + offset*8, y + offset*14,
                    x + offset*7, y + offset*14,
                    x + offset*7, y + offset*13,
                    x + offset*8, y + offset*13,
                    // LEFT QUAD
                    x + offset*7, y + offset*13,
                    x + offset*8, y + offset*13,
                    x + offset*8, y + offset*14,
                    x + offset*7, y + offset*14,
                    // RIGHT QUAD
                    x + offset*7, y + offset*13,
                    x + offset*8, y + offset*13,
                    x + offset*8, y + offset*14,
                    x + offset*7, y + offset*14
                };
            // Grass - top (2,9), bottom dirt (2,0), sides (3,0)
            // Also used for Debug (6) and any unknown ID
            case 0:
            // TODO: better default case
            default: 
                return new float[] {
                    // TOP (first face drawn by createCube) - grass top
                    x + offset*3, y + offset*10,
                    x + offset*2, y + offset*10,
                    x + offset*2, y + offset*9,
                    x + offset*3, y + offset*9,
                    // BOTTOM QUAD - dirt
                    x + offset*3, y + offset*1,
                    x + offset*2, y + offset*1,
                    x + offset*2, y + offset*0,
                    x + offset*3, y + offset*0,
                    // FRONT QUAD
                    x + offset*3, y + offset*0,
                    x + offset*4, y + offset*0,
                    x + offset*4, y + offset*1,
                    x + offset*3, y + offset*1,
                    // BACK QUAD
                    x + offset*4, y + offset*1,
                    x + offset*3, y + offset*1,
                    x + offset*3, y + offset*0,
                    x + offset*4, y + offset*0,
                    // LEFT QUAD
                    x + offset*3, y + offset*0,
                    x + offset*4, y + offset*0,
                    x + offset*4, y + offset*1,
                    x + offset*3, y + offset*1,
                    // RIGHT QUAD
                    x + offset*3, y + offset*0,
                    x + offset*4, y + offset*0,
                    x + offset*4, y + offset*1,
                    x + offset*3, y + offset*1};
        
        }
    }
    
    // Method: generateTerrain
    // Purpose: fills Blocks with a layered heightmap from two simplex noises,
    // small rolling hills plus rare large mountains, like Minecraft
    private void generateTerrain(int seed) 
    {
 
        // Low persistence = smooth hills; larger feature size = wider shapes
        // REPLACE tempSeed with SEED when finishing.
        // Chunks are generated on random numbers for the sake of showing it's capabilities
        SimplexNoise hills = new SimplexNoise(48, 0.35, seed);
        SimplexNoise mountains = new SimplexNoise(128, 0.5, seed + 1);
        
        Blocks = new Block[CHUNK_SIZE][CHUNK_SIZE][CHUNK_SIZE];
        
        for (int x = 0; x < CHUNK_SIZE; x++) {
            for (int z = 0; z < CHUNK_SIZE; z++) {
                // World block coordinates, so neighboring chunks would line up
                int wx = StartX / CUBE_LENGTH + x;
                int wz = StartZ / CUBE_LENGTH + z;
                
                // 2D noise per column
                double base = hills.getNoise(wx, wz);               // about -1 to 1
                double m = (mountains.getNoise(wx, wz) + 1) / 2;    // 0 to 1
                m = m * m * m;                                      // cubing makes mountains rare
                
                int height = (int) (SEA_LEVEL + base * 4 + m * (CHUNK_SIZE - SEA_LEVEL - 2));
                
                height = Math.max(1, Math.min(CHUNK_SIZE - 1, height));
                
                // Fill the column in layers bottom to top
                for (int y = 0; y < CHUNK_SIZE; y++) {
                    Block.BlockType type = null;    // null = air
                    
                    if (y == 0) {
                        type = Block.BlockType.BlockType_Bedrock;
                    } else if (y < height - 3) {
                        type = Block.BlockType.BlockType_Stone;
                    } else if (y < height) {
                        type = Block.BlockType.BlockType_Dirt;
                    } else if (y == height) {
                        type = (height <= SEA_LEVEL + 1) 
                                ? Block.BlockType.BlockType_Sand     // beaches
                                : Block.BlockType.BlockType_Grass;
                    } else if (y <= SEA_LEVEL) {
                        type = Block.BlockType.BlockType_Water;     // lakes
                    }
                    
                    if (type != null) {
                        Blocks[x][y][z] = new Block(type);
                    }
                }
            }
        }
    }
    
    // Method: collidesWithBox
    // Purpose: AABB collision test against the chunk's uniform grid.
    // Broad phase: only the grid cells the box overlaps are checked.
    // Narrow phase: a solid cell there means the x, y, and z intervals all overlap.
    public boolean collidesWithBox(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        int yOffset = (int) (CHUNK_SIZE * 0.8);
        
        // Convert the box's corners to the range of grid cells it touches
        int x0 = (int) Math.floor((minX - StartX + 1) / CUBE_LENGTH);
        int x1 = (int) Math.floor((maxX - StartX + 1) / CUBE_LENGTH);
        int y0 = (int) Math.floor((minY - yOffset + 1) / CUBE_LENGTH);
        int y1 = (int) Math.floor((maxY - yOffset + 1) / CUBE_LENGTH);
        int z0 = (int) Math.floor((minZ - StartZ + CUBE_LENGTH) / CUBE_LENGTH);
        int z1 = (int) Math.floor((maxZ - StartZ + CUBE_LENGTH) / CUBE_LENGTH);
        
        // Clamp to the chunk; outside counts as air
        x0 = Math.max(0, x0);
        x1 = Math.min(CHUNK_SIZE - 1, x1);
        y0 = Math.max(0, y0);
        y1 = Math.min(CHUNK_SIZE - 1, y1);
        z0 = Math.max(0, z0);
        z1 = Math.min(CHUNK_SIZE - 1, z1);
        
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    Block b = Blocks[x][y][z];
                    
                    if (b != null && b.getID() != Block.BlockType.BlockType_Water.GetID()) {
                        return true;    // water isn't solid
                    }
                }
            }
        }
        
        return false;
    }
    
    // Method: getStartX 
    // Method: getStartZ
    // Purpose: lets the camera find which chunk a grid cell belongs to
    public int getStartX() {
        return StartX;
    }
    
    public int getStartZ() {
        return StartZ;
    }
    
    // Method: getBlock
    // Purpose: returns the block at local grid coordinates (null = air or out of range)
    public Block getBlock(int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0 || x >= CHUNK_SIZE || y >= CHUNK_SIZE || z >= CHUNK_SIZE) {
            return null;
        }
        
        return Blocks[x][y][z];
    }
    
    // Method: setBlock
    // Purpose: changes one block (null type = remove it) and rebuilds this chunk's mesh
    public void setBlock(int x, int y, int z, Block.BlockType type) {
        if (x < 0 || y < 0 || z < 0 || x >= CHUNK_SIZE || y >= CHUNK_SIZE || z >= CHUNK_SIZE) {
            return;
        }
        
        Blocks[x][y][z] = (type == null) ? null : new Block(type);
        
        rebuildMesh(StartX, StartY, StartZ);
    }
    
     //TO DO
    // Method: generateAlienTerrain
    // Purpose: fills Blocks with a layered heightmap from two simplex noises,
    // Generally uneven flat land with sudden spikes/hyper-terrain, like Dragon-Ball babeee
    private void generateAlienTerrain(int seed)
    {

        // Low persistence = smooth hills; larger feature size = wider shapes
        SimplexNoise hills = new SimplexNoise(65, 0.45, seed); //Should be fairly flat terrain with little variation
        //28 0.65 : somewhat desired results
        // 65 0.85 : The Maze(tm)
        //75 0.75 : More Karst like plateaus
        SimplexNoise Karst = new SimplexNoise(85, 0.75, seed + 1); //Should be hyper vertical structures
        //SimplexNoise pillars = new SimplexNoise(65, 0.65, seed + 2);

        Blocks = new Block[CHUNK_SIZE][CHUNK_SIZE][CHUNK_SIZE];
        int chance = 0;
        for (int x = 0; x < CHUNK_SIZE; x++) 
        {
            for (int z = 0; z < CHUNK_SIZE; z++) 
            {
                // World block coordinates, so neighboring chunks would line up
                int wx = StartX / CUBE_LENGTH + x;
                int wz = StartZ / CUBE_LENGTH + z;

                // 2D noise per column             // about -1 to 1
                double base = (hills.getNoise(wx, wz) - 0.15);  // about -1 to 1, minus 0.15 for more visible water
                double m = (Karst.getNoise(wx, wz) + 1) / 2;    // 0 to 1
                m = m * m * m * m; //* m;                              // More m's means more rare
                //Trying my darndest to get am mix of Karst with pillars
                //double n = (pillars.getNoise(wx, wz));
                //n = n * n * n; //* n;

                //Adds sea level
                int height = (int) (SEA_LEVEL + base * 4 + m * (CHUNK_SIZE - SEA_LEVEL - 2));

                //MAximum height
                height = Math.max(1, Math.min(CHUNK_SIZE - 1, height));

                // Fill the column in layers bottom to top
                for (int y = 0; y < CHUNK_SIZE; y++) 
                {
                    Block.BlockType type = null;    // null = air
                    if (y == 0) {
                        type = Block.BlockType.BlockType_Bedrock;
                    } else if (y < height/2) {
                        type = Block.BlockType.BlockType_DeepStone;
                    } else if (y < height) 
                    {
                        //Chance for ore should be lower if on the surface
                        chance = (height < SEA_LEVEL) 
                                ? r.nextInt() % 15 
                                : r.nextInt() % 50;
                        if(chance == 0)
                        {
                            type = Block.BlockType.BlockType_OxygenOre;
                        }
                        else
                        {
                            type = Block.BlockType.BlockType_AlienStone;
                        }
                    }
                    else if (y == height) {
                        if(height <= SEA_LEVEL + 1)
                        {
                            type = Block.BlockType.BlockType_SpongeFungus;
                        } 
                        else
                        {
                            chance = r.nextInt() % 100;
                            if(chance == 0)
                            {
                                type = Block.BlockType.BlockType_MrFarkle;
                            }
                            else if (chance == 1 || chance == 2)
                            {
                                type = Block.BlockType.BlockType_Skull;
                            }
                            else
                            {
                                type = Block.BlockType.BlockType_AlienStone;
                            }
                        }

                    }
                    else if (y <= SEA_LEVEL) {
                        type = Block.BlockType.BlockType_Flurp;     // lakes
                    }

                    //Need a way to tell if the block below is a dirt block
                    //That way if this block is empty, then we can make it a grass block
                    /*
                    if(Blocks[x][y-1][z])
                    {
                        
                    }
                    */

                    if (type != null) 
                    {
                        Blocks[x][y][z] = new Block(type);
                    }
                }
            }   
        }
    }
    
    
    public void cleanup() {
        glDeleteBuffers(VBOVertexHandle);
        glDeleteBuffers(VBOColorHandle);
        glDeleteBuffers(VBOTextureHandle);
    }

    public Chunk(int startX, int startY, int startZ, int seed, int terrainFlag) 
    {

        //height = (startY + (int)(100*noise.getNoise(i,j,k)) * CUBE_LENGTH);
        // This is how we find the sprite file in our directory
        try {
            texture = TextureLoader.getTexture("PNG", ResourceLoader.getResourceAsStream("VoxelWorldPackage/terrain.png"), GL_NEAREST);
        } catch(Exception e) {
            System.out.print("ER-ROAR!");
            e.printStackTrace();
        }
        
        
        
        // Initialize handles exactly once here
        VBOColorHandle = glGenBuffers();
        VBOVertexHandle = glGenBuffers();
        VBOTextureHandle = glGenBuffers();
        
        StartX = startX;
        StartY = startY;
        StartZ = startZ;
        
        
        switch(terrainFlag)
        {
            case 1:
            {
                generateAlienTerrain(seed);
                break;
            }
            case 0:
            default:
            {
                generateTerrain(seed);
                break;
            }
        }
        
        
        rebuildMesh(startX, startY, startZ);

    }
}
