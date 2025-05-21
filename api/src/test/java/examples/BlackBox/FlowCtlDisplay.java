package examples.BlackBox;

import java.awt.Checkbox;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;

import static java.lang.System.getLogger;


public class FlowCtlDisplay extends Panel implements ItemListener {

    private static final Logger logger = getLogger(FlowCtlDisplay.class.getName());

    SerialPort port = null;
    Label DTRLabel;
    final Label RTSLabel;
    final Label XONLabel;
    final Label RCVLabel;
    final Label XMTLabel;
    final Checkbox RCVRTS;
    final Checkbox XMTRTS;
    final Checkbox RCVXON;
    final Checkbox XMTXON;
    private final Color onColor;
    private final Color offColor;

    public FlowCtlDisplay(SerialPort port) {
        this.setPort(port);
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

    public void setPort(SerialPort port) {
        this.port = port;
    }

    public void showValues() {
        if (this.port != null) {
            int mode = this.port.getFlowControlMode();
            if ((mode & 1) > 0) {
                this.RCVRTS.setState(true);
                this.RCVRTS.setForeground(this.onColor);
            } else {
                this.RCVRTS.setState(false);
                this.RCVRTS.setForeground(this.offColor);
            }

            if ((mode & 4) > 0) {
                this.RCVXON.setState(true);
                this.RCVXON.setForeground(this.onColor);
            } else {
                this.RCVXON.setState(false);
                this.RCVXON.setForeground(this.offColor);
            }

            if ((mode & 2) > 0) {
                this.XMTRTS.setState(true);
                this.XMTRTS.setForeground(this.onColor);
            } else {
                this.XMTRTS.setState(false);
                this.XMTRTS.setForeground(this.offColor);
            }

            if ((mode & 8) > 0) {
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

    @Override
    public void itemStateChanged(ItemEvent event) {
        String item = (String) event.getItem();
        int flowcontrol = 0;
        if (this.port != null) {
            if (this.RCVRTS.getState()) {
                flowcontrol |= 1;
            }

            if (this.RCVXON.getState()) {
                flowcontrol |= 4;
            }

            if (this.XMTRTS.getState()) {
                flowcontrol |= 2;
            }

            if (this.XMTXON.getState()) {
                flowcontrol |= 8;
            }

            try {
                this.port.setFlowControlMode(flowcontrol);
            } catch (UnsupportedCommOperationException e) {
                logger.log(Level.ERROR, e.getMessage(), e);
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
