package examples.BlackBox;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Label;
import java.awt.Panel;
import javax.comm.SerialPort;


public class CtlSigDisplay extends Panel {

    SerialPort port = null;
    final Label SELLabel;
    final Label BSYLabel;
    final Label TOLabel;
    final ToggleLabel PELabel;
    final Label POLabel;
    final Label BELabel;
    final ToggleLabel OELabel;
    final ToggleLabel FELabel;
    final ToggleLabel BILabel;
    boolean DA;
    boolean BE;
    private final Color onColor;
    private final Color offColor;

    public CtlSigDisplay(SerialPort port) {
        this.setPort(port);
        this.setLayout(new FlowLayout());
        this.SELLabel = new Label("SEL");
        this.add(this.SELLabel);
        this.BSYLabel = new Label("BSY");
        this.add(this.BSYLabel);
        this.TOLabel = new Label("TO");
        this.add(this.TOLabel);
        this.PELabel = new ToggleLabel("PE");
        this.add(this.PELabel);
        this.POLabel = new Label("PO");
        this.add(this.POLabel);
        this.OELabel = new ToggleLabel("OE");
        this.FELabel = new ToggleLabel("FE");
        this.BILabel = new ToggleLabel("BI");
        this.DA = false;
        this.BELabel = new Label("BE");
        this.add(this.BELabel);
        this.BE = true;
        this.onColor = Color.green;
        this.offColor = Color.black;
    }

    public void setPort(SerialPort port) {
        this.port = port;
    }

    public void showValues() {
        if (this.port != null) {
            this.SELLabel.setForeground(this.port.isDSR() ? this.onColor : this.offColor);
            this.BSYLabel.setForeground(this.port.isRTS() ? this.onColor : this.offColor);
        }
    }

    public void showErrorValues() {
        if (this.port != null) {
            this.TOLabel.setForeground(this.port.isDTR() ? this.onColor : this.offColor);
            this.PELabel.setForeground(this.port.isRTS() ? this.onColor : this.offColor);
            this.POLabel.setForeground(this.port.isCD() ? this.onColor : this.offColor);
            this.BELabel.setForeground(this.BE ? this.onColor : this.offColor);
        }
    }

    public void clearValues() {
        this.SELLabel.setForeground(this.offColor);
        this.BSYLabel.setForeground(this.offColor);
    }

    public void clearErrorValues() {
        this.TOLabel.setForeground(this.offColor);
        this.PELabel.setForeground(this.offColor);
        this.POLabel.setForeground(this.offColor);
        this.BELabel.setForeground(this.offColor);
    }
}
