/***************************************************************
* file: GUI.java
* authors: Isabeau Cantoran, Kian Naderi, Jacob Carrasco. (The Farklers)
* class: CS 4450.01 - Computer Graphics
*
* assignment: Check Point 1
* date last modified: 10/17/2026
*
* purpose: A class used to handle the rendering of the save/load GUI and run the update functions
* for the buttons.
*
****************************************************************
/*

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package VoxelWorldPackage;

import java.util.ArrayList;
import static org.lwjgl.opengl.GL11.*;
import java.time.Instant;
import org.lwjgl.input.Mouse;

public class GUI {
    public static final float VIRTUAL_WIDTH = 1920.0f;
    public static final float VIRTUAL_HEIGHT = 1080.0f;

    private boolean buildComplete = false;
    private Button saveBtn;
    private Button loadBtn;
    private ArrayList<SaveFileSlot> saveFiles = new ArrayList<>();
    
    private UIElement titleText;
    private UIElement saveFilesContainer;
    
    private int savedSeed; 
    private LoadAction load;
    private SaveAction save;
    private SelectAction selectSlot;
    
    private SaveFileSlot selectedSaveFileSlot;
    private FPCameraController worldReference;

    public GUI(FPCameraController f) {
        selectSlot = new SelectAction(this);
        worldReference = f;
    }

    public boolean getBuildComplete() {
        return buildComplete;
    }

    public void setBuildComplete(boolean b) {
        buildComplete = b;
    }

    public void buildGUI() { 
        float[] text    = { 1.0f, 1.0f, 1.0f, 1.0f };  // White text (alpha 1.0f)
        float[] normal  = { 0.2f, 0.2f, 0.2f, 1.0f };  // Dark gray
        float[] hover   = { 0.35f, 0.35f, 0.35f, 1.0f }; // Lighter gray
        float[] pressed = { 0.1f, 0.5f, 0.8f, 1.0f };  // Blue highlight
        float[] clear = { 0.0f, 0.0f, 0.0f, 0.0f };
  
        int[] p = {savedSeed};

        float titleW = 800.0f;
        float titleH = 120.0f;
        titleText = new UIElement(
            (VIRTUAL_WIDTH - titleW) / 2.0f, 
            VIRTUAL_HEIGHT * 0.08f, 
            titleW, 
            titleH, 
            "Settings", 40, clear
        );
        
        float containerW = VIRTUAL_WIDTH * 0.75f;
        float containerH = VIRTUAL_HEIGHT * 0.50f;
        float containerX = (VIRTUAL_WIDTH - containerW) / 2.0f;
        float containerY = VIRTUAL_HEIGHT * 0.24f;
        saveFilesContainer = new UIElement(containerX, containerY, containerW, containerH, "", 1, normal);
        
        load = new LoadAction(this);
        save = new SaveAction(this);

        float btnW = 360.0f;
        float btnH = 90.0f;
        float btnY = VIRTUAL_HEIGHT * 0.78f;
        float btnSpacing = 60.0f;

        saveBtn = new Button(
            (VIRTUAL_WIDTH / 2.0f) - btnW - (btnSpacing / 2.0f), 
            btnY, btnW, btnH, "Save", 18, normal, hover, pressed, save, p
        );
        loadBtn = new Button(
            (VIRTUAL_WIDTH / 2.0f) + (btnSpacing / 2.0f), 
            btnY, btnW, btnH, "Load", 18, normal, hover, pressed, load, p
        );
    
        setBuildComplete(true);
    }
    
    public void addSaveFileSlot(int id, int seed, Instant timestamp) { 
        float[] normal  = { 0.35f, 0.35f, 0.35f, 1.0f };
        float[] hover   = { 0.65f, 0.65f, 0.65f, 1.0f };
        float[] pressed = { 0.1f, 0.5f, 0.8f, 1.0f };
        
        float padding = 15.0f;
        float slotWidth = (saveFilesContainer.width / 2.0f) - (padding * 1.5f);
        float slotHeight = (saveFilesContainer.height / 4.0f) - (padding * 1.25f);
        
        int index = saveFiles.size();
        if (index >= 8) return;

        int col = index / 4;
        int row = index % 4; 

        float xVal = saveFilesContainer.x + padding + (col * (slotWidth + padding));
        float yVal = saveFilesContainer.y + padding + (row * (slotHeight + padding));
        
        SaveFileSlot saveFileSlot = new SaveFileSlot(
            xVal, yVal, slotWidth, slotHeight, 18, normal, hover, pressed, selectSlot, id, seed, timestamp
        );
        saveFiles.add(saveFileSlot);
    }

    public void renderGUI() {
        if (!buildComplete) return;
        
        glMatrixMode(GL_PROJECTION);
        glPushMatrix();
        glLoadIdentity();
        glOrtho(0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT, 0, -1, 1);

        glMatrixMode(GL_MODELVIEW);
        glPushMatrix();
        glLoadIdentity();

        glDisable(GL_DEPTH_TEST);
        glDisable(GL_LIGHTING);
        glDisable(GL_TEXTURE_2D);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        
        glColor4f(0.0f, 0.0f, 0.0f, 0.5f);
        glBegin(GL_QUADS);
            glVertex2f(0.0f, 0.0f);
            glVertex2f(0.0f, VIRTUAL_HEIGHT);
            glVertex2f(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            glVertex2f(VIRTUAL_WIDTH, 0.0f);
        glEnd();

        saveFilesContainer.render();
        titleText.render();
        
        saveBtn.update();
        saveBtn.render();
        loadBtn.update();
        loadBtn.render();
        for (SaveFileSlot s : saveFiles) {
            s.update();
            s.render();
        }

        glDisable(GL_BLEND);
        glEnable(GL_TEXTURE_2D);
        glEnable(GL_LIGHTING);
        glEnable(GL_DEPTH_TEST);

        glMatrixMode(GL_PROJECTION);
        glPopMatrix();
        glMatrixMode(GL_MODELVIEW);
        glPopMatrix();
    }

    public void destroyGUI() {
        setBuildComplete(false);
    }
    
    public void setSavedSeed(int s) {
        savedSeed = s;
    }
    
    public int getSaveFileCount() {
        return saveFiles.size();
    }
    
    public SaveFileSlot getSelectedSaveFileSlot() {
        return selectedSaveFileSlot;
    }
    
    public void setSelectedSaveFileSlot(SaveFileSlot s) {
        selectedSaveFileSlot = s;  
        for (SaveFileSlot save : saveFiles) {
            if (!save.equals(s)) {
                save.deselect();
            }
        }
    }
    
    public void loadSelectedSeed() {
        if (selectedSaveFileSlot == null) return;
        worldReference.updateSeed(selectedSaveFileSlot.getSeed());
        destroyGUI();
        Mouse.setGrabbed(true);
    }
}
