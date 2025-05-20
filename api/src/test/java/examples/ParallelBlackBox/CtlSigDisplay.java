package examples.ParallelBlackBox;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Label;
import java.awt.Panel;
import javax.comm.ParallelPort;


public class CtlSigDisplay extends Panel {

    ParallelPort port = null;
    final Label SELLabel;
    final Label BSYLabel;
    final Label TOLabel;
    final Label PELabel;
    final Label POLabel;
    final Label BELabel;
    public boolean DA;
    public boolean BE;
    private final Color onColor;
    private final Color offColor;

    public CtlSigDisplay(ParallelPort var1) {
        this.setPort(var1);
        this.setLayout(new FlowLayout());
        this.SELLabel = new Label("SEL");
        this.add(this.SELLabel);
        this.BSYLabel = new Label("BSY");
        this.add(this.BSYLabel);
        this.TOLabel = new Label("TO");
        this.add(this.TOLabel);
        this.PELabel = new Label("PE");
        this.add(this.PELabel);
        this.POLabel = new Label("PO");
        this.add(this.POLabel);
        this.DA = false;
        this.BELabel = new Label("BE");
        this.add(this.BELabel);
        this.BE = true;
        this.onColor = Color.green;
        this.offColor = Color.black;
    }

    public void setPort(ParallelPort var1) {
        this.port = var1;
    }

    public void showValues() {
        if (this.port != null) {
            this.SELLabel.setForeground(this.port.isPrinterSelected() ? this.onColor : this.offColor);
            this.BSYLabel.setForeground(this.port.isPrinterBusy() ? this.onColor : this.offColor);
        }

    }

    public void showErrorValues() {
        if (this.port != null) {
            this.TOLabel.setForeground(this.port.isPrinterTimedOut() ? this.onColor : this.offColor);
            this.PELabel.setForeground(this.port.isPrinterError() ? this.onColor : this.offColor);
            this.POLabel.setForeground(this.port.isPaperOut() ? this.onColor : this.offColor);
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
