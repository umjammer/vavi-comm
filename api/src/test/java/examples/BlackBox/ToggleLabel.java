import java.awt.Color;
import java.awt.Label;


public class ToggleLabel extends Label {

    private Color onColor;
    private Color offColor;
    private boolean state;

    public ToggleLabel(String var1) {
        super(var1);
        this.onColor = Color.green;
        this.offColor = Color.black;
        this.state = false;
        this.setForeground(this.offColor);
    }

    public boolean getState() {
        return this.state;
    }

    public void setState(boolean var1) {
        this.state = var1;
        this.setForeground(var1 ? this.onColor : this.offColor);
    }
}
