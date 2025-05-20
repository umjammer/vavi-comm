import java.awt.Checkbox;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;


public class FlowCtlDisplay extends Panel implements ItemListener {

    SerialPort port = null;
    Label RTSLabel;
    Label XONLabel;
    Label RCVLabel;
    Label XMTLabel;
    Checkbox RCVRTS;
    Checkbox XMTRTS;
    Checkbox RCVXON;
    Checkbox XMTXON;
    private Color onColor;
    private Color offColor;

    public FlowCtlDisplay(SerialPort var1) {
        this.setPort(var1);
        this.setLayout(new GridLayout(0, 3));
        this.add(new Label(""));
        this.RTSLabel = new Label("RTS/CTS");
        this.add(this.RTSLabel);
        this.XONLabel = new Label("XON/XOFF");
        this.add(this.XONLabel);
        this.RCVLabel = new Label("RCV");
        this.add(this.RCVLabel);
        this.RCVRTS = new Checkbox();
        this.RCVRTS.addItemListener(this);
        this.add(this.RCVRTS);
        this.RCVXON = new Checkbox();
        this.RCVXON.addItemListener(this);
        this.add(this.RCVXON);
        this.XMTLabel = new Label("XMT");
        this.add(this.XMTLabel);
        this.XMTRTS = new Checkbox();
        this.XMTRTS.addItemListener(this);
        this.add(this.XMTRTS);
        this.XMTXON = new Checkbox();
        this.XMTXON.addItemListener(this);
        this.add(this.XMTXON);
        this.onColor = Color.green;
        this.offColor = Color.black;
    }

    public void setPort(SerialPort var1) {
        this.port = var1;
    }

    public void showValues() {
        if (this.port != null) {
            int var1 = this.port.getFlowControlMode();
            if ((var1 & 1) > 0) {
                this.RCVRTS.setState(true);
                this.RCVRTS.setForeground(this.onColor);
            } else {
                this.RCVRTS.setState(false);
                this.RCVRTS.setForeground(this.offColor);
            }

            if ((var1 & 4) > 0) {
                this.RCVXON.setState(true);
                this.RCVXON.setForeground(this.onColor);
            } else {
                this.RCVXON.setState(false);
                this.RCVXON.setForeground(this.offColor);
            }

            if ((var1 & 2) > 0) {
                this.XMTRTS.setState(true);
                this.XMTRTS.setForeground(this.onColor);
            } else {
                this.XMTRTS.setState(false);
                this.XMTRTS.setForeground(this.offColor);
            }

            if ((var1 & 8) > 0) {
                this.XMTXON.setState(true);
                this.XMTXON.setForeground(this.onColor);
            } else {
                this.XMTXON.setState(false);
                this.XMTXON.setForeground(this.offColor);
            }
        } else {
            this.clearValues();
        }

    }

    public void itemStateChanged(ItemEvent var1) {
        String var2 = (String) var1.getItem();
        int var3 = 0;
        if (this.port != null) {
            if (this.RCVRTS.getState()) {
                var3 |= 1;
            }

            if (this.RCVXON.getState()) {
                var3 |= 4;
            }

            if (this.XMTRTS.getState()) {
                var3 |= 2;
            }

            if (this.XMTXON.getState()) {
                var3 |= 8;
            }

            try {
                this.port.setFlowControlMode(var3);
            } catch (UnsupportedCommOperationException var5) {
                var5.printStackTrace();
            }
        }

        this.showValues();
    }

    public void clearValues() {
        this.RCVRTS.setState(false);
        this.RCVRTS.setForeground(this.offColor);
        this.RCVXON.setState(false);
        this.RCVXON.setForeground(this.offColor);
        this.XMTRTS.setState(false);
        this.XMTRTS.setForeground(this.offColor);
        this.XMTXON.setState(false);
        this.XMTXON.setForeground(this.offColor);
    }
}
