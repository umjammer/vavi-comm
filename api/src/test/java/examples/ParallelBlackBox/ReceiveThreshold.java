import java.awt.BorderLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.comm.ParallelPort;
import javax.comm.UnsupportedCommOperationException;


public class ReceiveThreshold extends Panel implements MouseListener, ActionListener {

    private int value;
    private int defaultValue;
    private Label label;
    private TextField data;
    private ParallelPort port = null;
    private boolean inputBuffer;

    public ReceiveThreshold(int var1, ParallelPort var2) {
        this.setPort(var2);
        this.inputBuffer = this.inputBuffer;
        this.setLayout(new BorderLayout());
        this.label = new Label("Threshold");
        this.label.addMouseListener(this);
        this.add("West", this.label);
        this.data = new TextField((new Integer(this.defaultValue)).toString(), var1);
        this.data.addActionListener(this);
        this.add("East", this.data);
        this.showValue();
        this.defaultValue = this.value;
    }

    public void setPort(ParallelPort var1) {
        this.port = var1;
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
        this.data.setText((new Integer(this.getValue())).toString());
    }

    public void setValue(int var1) {
        if (this.port != null) {
            if (var1 > 0) {
                try {
                    this.port.enableReceiveThreshold(var1);
                } catch (UnsupportedCommOperationException var3) {
                    var3.printStackTrace();
                }
            } else {
                this.port.disableReceiveThreshold();
            }
        }

        this.showValue();
    }

    public void setDefaultValue(int var1) {
        this.defaultValue = var1;
    }

    public void actionPerformed(ActionEvent var1) {
        String var2 = var1.getActionCommand();

        try {
            Integer var3 = new Integer(var2);
            this.setValue(var3);
        } catch (NumberFormatException var4) {
            System.out.println("Bad value = " + var1.getActionCommand());
            this.showValue();
        }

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
