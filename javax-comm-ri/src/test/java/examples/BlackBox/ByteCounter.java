package examples.BlackBox;

import java.awt.BorderLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;


public class ByteCounter extends Panel implements MouseListener {

    private long value;
    private long defaultValue;
    private final Label countLabel;
    private final TextField counter;

    public ByteCounter(String label, int columnSize, int value) {
        this.setLayout(new BorderLayout());
        this.countLabel = new Label(label);
        this.countLabel.addMouseListener(this);
        this.add("West", this.countLabel);
        this.counter = new TextField(String.valueOf(value), columnSize);
        this.add("East", this.counter);
        this.value = value;
        this.defaultValue = value;
    }

    public ByteCounter(String label, int columnSize) {
        this(label, columnSize, 0);
    }

    public long getValue() {
        return this.value;
    }

    public void setValue(long value) {
        this.value = value;
        this.counter.setText(String.valueOf(this.value));
    }

    public void setDefaultValue(long defaultValue) {
        this.defaultValue = defaultValue;
    }

    public void incrementValue(long inclement) {
        this.value += inclement;
        this.counter.setText(String.valueOf(this.value));
    }

    @Override
    public void mouseClicked(MouseEvent event) {
    }

    @Override
    public void mouseEntered(MouseEvent event) {
    }

    @Override
    public void mouseExited(MouseEvent event) {
    }

    @Override
    public void mousePressed(MouseEvent event) {
        this.setValue(this.defaultValue);
    }

    @Override
    public void mouseReleased(MouseEvent event) {
    }
}
