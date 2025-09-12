package examples.ParallelBlackBox;

import java.awt.BorderLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import javax.comm.ParallelPort;
import javax.comm.UnsupportedCommOperationException;

import static java.lang.System.getLogger;


public class ReceiveThreshold extends Panel implements MouseListener, ActionListener {

    private static final Logger logger = getLogger(ReceiveThreshold.class.getName());

    private int value;
    private int defaultValue;
    private final Label label;
    private final TextField data;
    private ParallelPort port = null;
    private boolean inputBuffer;

    public ReceiveThreshold(int columns, ParallelPort port) {
        this.setPort(port);
        this.setLayout(new BorderLayout());
        this.label = new Label("Threshold");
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
        if (this.port != null && this.port.isReceiveThresholdEnabled()) {
            this.value = this.port.getReceiveThreshold();
        } else {
            this.value = 0;
        }

        return this.value;
    }

    public void showValue() {
        this.data.setText(String.valueOf(this.getValue()));
    }

    public void setValue(int thresh) {
        if (this.port != null) {
            if (thresh > 0) {
                try {
                    this.port.enableReceiveThreshold(thresh);
                } catch (UnsupportedCommOperationException e) {
                    logger.log(Level.ERROR, e.getMessage(), e);
                }
            } else {
                this.port.disableReceiveThreshold();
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
            Integer size = Integer.parseInt(actionCommand);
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
