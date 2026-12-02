/***************************************************************
* file: SaveFileSlot.java
* authors: Isabeau Cantoran, Kian Naderi, Jacob Carrasco. (The Farklers)
* class: CS 4450.01 - Computer Graphics
*
* assignment: Semester Project - Final Check Point
* date last modified: 10/17/2026
*
* purpose: A child of the Button class with specialized data containers and functionality for save file slots
*
****************************************************************
/*

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package VoxelWorldPackage;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import java.time.Instant;

/**
 *
 * @author crowbot
 */
public class SaveFileSlot extends Button {    
    private int saveID;
    private Instant timestamp;
    private int savedSeed;
    
    private boolean isSelected = false;
    
    public SaveFileSlot(float x, float y, float width, float height, int fontSize, float[] normalColor, 
            float[] hoverColor, float[] pressedColor, ButtonAction onClickAction, int id, int seed, Instant timestamp) {
        int[] params = {};
        String text = "SAVE " + id + " saved " + timestamp + " // SEED: " + seed;
        super(x, y, width, height, text, fontSize, normalColor, hoverColor, pressedColor, onClickAction, params);
        saveID = id;
        savedSeed = seed;
        this.timestamp = timestamp;
    }
    
    // method: update
    // purpose: Checks if hovered and clicked using resolution-neutral coordinates, does not automatically unselect like base Button
    @Override 
    public void update() {
        float mouseX = (Mouse.getX() / (float) Display.getWidth()) * VIRTUAL_WIDTH;
        float mouseY = ((Display.getHeight() - Mouse.getY()) / (float) Display.getHeight()) * VIRTUAL_HEIGHT;
        boolean isMouseDown = Mouse.isButtonDown(0);

        isHovered = mouseX >= x && mouseX <= x + width &&
                    mouseY >= y && mouseY <= y + height;

        if (isHovered) {
            if (isMouseDown) {
                isPressed = true;
            } else {
                if (isPressed && wasMouseDown) {
                    clickAction();
                }
            }
        }

        wasMouseDown = isMouseDown; 
    }
    
    // method: render
    // purpose: calls the render code of the parent Button but does not unselected color when unhovered
    @Override
    public void render() {
        if (isSelected) {
            setActiveColor(getPressedColor());
        } 
        super.render();
    }
    
    // method: clickAction
    // purpose: overrides the click action of the button to set or nullify the save slot button 
    @Override
    public void clickAction() {
        SelectAction s = (SelectAction)getAction();
        if (!isSelected) {
            isSelected = true;
            
            s.setSelectedSaveFileSlot(this);
            System.out.println("Selected Slot: SAVE ID " + saveID);
        } else {
            deselect();
            s.clearSelectedSaveFileSlot();
        }  
    }
    
    // method: deselect
    // purpose: denotes the save slot as unselected
    public void deselect() {
        isSelected = false;
        isPressed = false;
    }
    
    // method: getSaveID
    // purpose: returns the save id of the slot
    public int getSaveID() {
        return saveID;
    }
    
    // method: getSeed
    // purpose: returns the saved seed of the slot
    public int getSeed() {
        return savedSeed;
    }
    
    // method: getTimestamp
    // purpose: returns the saved timestamp of the slot
    public Instant getTimestamp() {
        return timestamp;
    }
    
    // method: overwriteData
    // purpose: overwrites the data stored in the slot with new data
    public void overwriteData(int id, int seed, Instant timestamp) {
        this.timestamp = timestamp;
        saveID = id;
        savedSeed = seed;
        setText("SAVE " + id + " saved " + timestamp + " // SEED: " + seed);
    }
}
