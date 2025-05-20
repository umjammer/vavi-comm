package examples.ParallelBlackBox;

import java.awt.FlowLayout;
import java.awt.Panel;
import javax.comm.ParallelPort;


public class ReceiveOptions extends Panel {

    private final ReceiveTimeout timeout;
    private final ReceiveThreshold threshold;
    private final ReceiveFraming framing;

    public ReceiveOptions(ParallelPort var1) {
        this.setLayout(new FlowLayout());
        this.timeout = new ReceiveTimeout(6, var1);
        this.add(this.timeout);
        this.threshold = new ReceiveThreshold(6, var1);
        this.add(this.threshold);
        this.framing = new ReceiveFraming(6, var1);
        this.add(this.framing);
    }

    public void setPort(ParallelPort var1) {
        this.timeout.setPort(var1);
        this.threshold.setPort(var1);
        this.framing.setPort(var1);
    }

    public void showValues() {
        this.timeout.showValue();
        this.threshold.showValue();
        this.framing.showValue();
    }

    public void clearValues() {
        this.timeout.setValue(0);
        this.threshold.setValue(0);
        this.framing.setValue(0);
    }
}
