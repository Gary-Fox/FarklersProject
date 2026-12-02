/***************************************************************
* file: LoadAction.java
* authors: Isabeau Cantoran, Kian Naderi, Jacob Carrasco. (The Farklers)
* class: CS 4450.01 - Computer Graphics
*
* assignment: Semester Project - Final Check Point
* date last modified: 10/17/2026
*
* purpose: A parent class for Buttons and SaveFileSlots, used on its own to build basic UI elements
* that are not clickable but can have colors and text
*
****************************************************************
/*

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package VoxelWorldPackage;

import java.awt.Font;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import static org.lwjgl.opengl.GL11.*;
import org.newdawn.slick.Color;
import org.newdawn.slick.TrueTypeFont;

public class UIElement {
    public float x, y, width, height;
    private float[] normalColor;
    private float[] activeColor;

    private String text;
    private TrueTypeFont font;
    private Color textColor = Color.white;

    public UIElement(float x, float y, float width, float height, String text, int fontSize, float[] normalColor) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
        Font awtFont = new Font("Arial", Font.BOLD, fontSize);
        TrueTypeFont guiFont = new TrueTypeFont(awtFont, true);
        this.font = guiFont;
        this.normalColor = normalColor;    
        activeColor = normalColor;
    }

    // method: render
    // purpose: renders the UI Element to the screen with the matching size, position, text, and color
    public void render() {
        glDisable(GL_TEXTURE_2D);
        glColor4f(activeColor[0], activeColor[1], activeColor[2], activeColor[3]);

        glBegin(GL_QUADS);
            glVertex2f(x, y);
            glVertex2f(x + width, y);
            glVertex2f(x + width, y + height);
            glVertex2f(x, y + height);
        glEnd();
      
        if (text != null && !text.isEmpty() && font != null) {
            glEnable(GL_TEXTURE_2D);
            glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

            // Prevent 3D settings from hiding 2D GUI text
            glDisable(GL_DEPTH_TEST);
            glDisable(GL_CULL_FACE);

            float textX = x + (width - font.getWidth(text)) / 2f;
            float textY = y + (height - font.getHeight(text)) / 2f;

            font.drawString(textX, textY, text, textColor);

            glDisable(GL_BLEND);
            glColor3f(1f, 1f, 1f);
        }
    }
    
    // method: getNormalColor
    // purpose: returns the color of the UI element
    public float[] getNormalColor() {
        return normalColor;
    }
    
    // method: setText
    // purpose: sets the text on the UI element
    public void setText(String text) {
        this.text = text;
    }
    
    // method: setActiveColor
    // purpose: sets the currently active color of the UI element
    public void setActiveColor(float[] a) {
        activeColor = a;
    }
    
}
