/***************************************************************
* file: Button.java
* authors: Isabeau Cantoran, Kian Naderi, Jacob Carrasco. (The Farklers)
* class: CS 4450.01 - Computer Graphics
*
* assignment: Semester Project - Final Check Point
* date last modified: 10/29/2026
*
* purpose: A class for UI buttons, handles their click action, hover and click feed back, basically
* any function or asthetic need that a good button should have.
*
****************************************************************
*/

package VoxelWorldPackage;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class Button extends UIElement {
    public static final float VIRTUAL_WIDTH = 1920.0f;
    public static final float VIRTUAL_HEIGHT = 1080.0f;

    private float[] hoverColor, pressedColor;
    public boolean isPressed = false;
    public boolean isHovered = false;
    public boolean wasMouseDown = false;
    
    private ButtonAction onClickAction;
    private int[] params;

    public Button(float x, float y, float width, float height, String text, int fontSize, 
                  float[] normalColor, float[] hoverColor, float[] pressedColor, 
                  ButtonAction onClickAction, int[] params) {
        super(x, y, width, height, text, fontSize, normalColor);
        this.hoverColor = hoverColor;
        this.pressedColor = pressedColor;
        this.onClickAction = onClickAction;
        this.params = params;
    }

    // method: update
    // purpose: Checks if hovered and clicked using resolution-neutral coordinates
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
                isPressed = false;
            }
        } else {
            isPressed = false;
        }

        wasMouseDown = isMouseDown;
    }
    
    // method: clickAction
    // purpose: Runs the onClick action of the assigned ButtonAction
    public void clickAction() {
        if (onClickAction != null) {
            onClickAction.onClick(params);
        }
    }

    // method: render
    // purpose: Overrides UIElement render call to include color changing on hover
    @Override
    public void render() {
        if (isPressed) {
            setActiveColor(pressedColor);
        } else if (isHovered) {
            setActiveColor(hoverColor);
        } else {
            setActiveColor(getNormalColor());
        }

        super.render();
    }
    
    // method: getHoverColor
    // purpose: returns hover color
    public float[] getHoverColor() {
        return hoverColor;
    }
    
    // method: getPressedColor
    // purpose: returns pressed color
    public float[] getPressedColor() {
        return pressedColor;
    }
    
    // method: getAction
    // purpose: returns assigned button action
    public ButtonAction getAction() {
        return onClickAction;
    }
}
