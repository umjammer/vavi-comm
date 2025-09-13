package examples.ParallelBlackBox;

import java.awt.BorderLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.comm.ParallelPort;


public class BufferSize extends Panel implements MouseListener, ActionListener {

    private int value;
    private int defaultValue;
    private final Label label;
    private final TextField data;
    private ParallelPort port = null;
    private final boolean inputBuffer;

    public BufferSize(int columns, ParallelPort port, boolean inputBuffer) {
        this.setPort(port);
        this.inputBuffer = inputBuffer;
        this.setLayout(new BorderLayout());
        this.label = new Label("Buffer Size");
        this.label.addMouseListener(this);
        this.add("West", this.label);
        this.data = new TextField(String.valueOf(this.defaultValue), columns);
        this.data.addActionListener(this);
        this.add("East", this.data);
        this.showValue();
        this.defaultValue = this.value;
    }

    public void setPort(ParallelPort port) {
        this.port = port;
    }

    public int getValue() {
        if (this.port != null) {
            if (this.inputBuffer) {
                this.value = this.port.getInputBufferSize();
            } else {
                this.value = this.port.getOutputBufferSize();
            }

            return this.value;
        } else {
            return 0;
        }
    }

    public void showValue() {
        this.data.setText(String.valueOf(this.getValue()));
    }

    public void setValue(int size) {
        if (this.port != null) {
            if (this.inputBuffer) {
                this.port.setInputBufferSize(size);
            } else {
                this.port.setOutputBufferSize(size);
            }
        }

        this.showValue();
    }

    public void setDefaultValue(int defaultValue) {
        this.defaultValue = defaultValue;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        String actionCommand = event.getActionCommand();

        try {
            int size = Integer.parseInt(actionCommand);
            this.setValue(size);
        } catch (NumberFormatException e) {
            System.out.println("Bad value = " + event.getActionCommand());
            this.showValue();
        }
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
