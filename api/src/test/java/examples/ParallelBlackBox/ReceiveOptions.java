package examples.ParallelBlackBox;

import java.awt.FlowLayout;
import java.awt.Panel;
import javax.comm.ParallelPort;


public class ReceiveOptions extends Panel {

    private final ReceiveTimeout timeout;
    private final ReceiveThreshold threshold;
    private final ReceiveFraming framing;

    public ReceiveOptions(ParallelPort port) {
        this.setLayout(new FlowLayout());
        this.timeout = new ReceiveTimeout(6, port);
        this.add(this.timeout);
        this.threshold = new ReceiveThreshold(6, port);
        this.add(this.threshold);
        this.framing = new ReceiveFraming(6, port);
        this.add(this.framing);
    }

    public void setPort(ParallelPort port) {
        this.timeout.setPort(port);
        this.threshold.setPort(port);
        this.framing.setPort(port);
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
