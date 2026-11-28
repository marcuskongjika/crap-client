package com.crapclient.Visuals;

/**
 * A HUD element that can be repositioned by dragging it in the ClickGUI.
 * The ClickGUI uses these bounds to draw a drag handle and move the element.
 */
public interface MovableHud {
    int getPosX();
    int getPosY();
    void setPos(int x, int y);
    int getWidth();
    int getHeight();
    String getName();
}
