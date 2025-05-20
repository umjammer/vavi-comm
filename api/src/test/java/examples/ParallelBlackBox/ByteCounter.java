import java.awt.BorderLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;


public class ByteCounter extends Panel implements MouseListener {

    private long value;
    private long defaultValue;
    private Label countLabel;
    private TextField counter;

    public ByteCounter(String var1, int var2, int var3) {
        this.setLayout(new BorderLayout());
        this.countLabel = new Label(var1);
        this.countLabel.addMouseListener(this);
        this.add("West", this.countLabel);
        this.counter = new TextField((new Integer(var3)).toString(), var2);
        this.add("East", this.counter);
        this.value = (long) var3;
        this.defaultValue = (long) var3;
    }

    public ByteCounter(String var1, int var2) {
        this(var1, var2, 0);
    }

    public long getValue() {
        return this.value;
    }

    public void setValue(long var1) {
        this.value = var1;
        this.counter.setText((new Long(this.value)).toString());
    }

    public void setDefaultValue(long var1) {
        this.defaultValue = var1;
    }

    public void incrementValue(long var1) {
        this.value += var1;
        this.counter.setText((new Long(this.value)).toString());
    }

    public void mouseClicked(MouseEvent var1) {
    }

    public void mouseEntered(MouseEvent var1) {
    }

    public void mouseExited(MouseEvent var1) {
    }

    public void mousePressed(MouseEvent var1) {
        this.setValue(this.defaultValue);
    }

    public void mouseReleased(MouseEvent var1) {
    }
}
