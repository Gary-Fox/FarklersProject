/***************************************************************
* file: SelectAction.java
* authors: Isabeau Cantoran, Kian Naderi, Jacob Carrasco. (The Farklers)
* class: CS 4450.01 - Computer Graphics
*
* assignment: Semester Project - Final Check Point
* date last modified: 10/17/2026
*
* purpose: A class used to contain the function ran when save file slots are selected
*
****************************************************************
/*

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package VoxelWorldPackage;

/**
 *
 * @author crowbot
 */
public class SelectAction implements ButtonAction{
    private GUI GUIReference;
    
    public SelectAction(GUI g) {
        GUIReference = g;
    }
    
    // method: onClick
    // purpose: makes the onClick action do nothing
    @Override
    public void onClick(int[] params) {
    }
    
    // method: setSelectedSaveFileSlot
    // purpose: sets the save file slot currently selected in GUI to itself
    public void setSelectedSaveFileSlot(SaveFileSlot s) {
        GUIReference.setSelectedSaveFileSlot(s);
    }
    
    // method: clearSelectedSaveFileSlot
    // purpose: clears the save file slot on deselection and sets the current one to null
    public void clearSelectedSaveFileSlot() {
        GUIReference.setSelectedSaveFileSlot(null);
    }
}
