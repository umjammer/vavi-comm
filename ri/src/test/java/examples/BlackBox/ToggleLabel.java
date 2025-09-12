package examples.BlackBox;

import java.awt.Color;
import java.awt.Label;


public class ToggleLabel extends Label {

    private final Color onColor;
    private final Color offColor;
    private boolean state;

    public ToggleLabel(String text) {
        super(text);
        this.onColor = Color.green;
        this.offColor = Color.black;
        this.state = false;
        this.setForeground(this.offColor);
    }

    public boolean getState() {
        return this.state;
    }

    public void setState(boolean state) {
        this.state = state;
        this.setForeground(state ? this.onColor : this.offColor);
    }
}
