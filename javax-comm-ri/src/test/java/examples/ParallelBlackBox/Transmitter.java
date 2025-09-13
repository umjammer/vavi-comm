package examples.ParallelBlackBox;

import java.awt.BorderLayout;
import java.awt.Checkbox;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.TextEvent;
import java.awt.event.TextListener;
import java.io.IOException;
import javax.comm.ParallelPort;


public class Transmitter extends Panel implements TextListener, ItemListener, Runnable {

    private final Panel p;
    private final Panel p1;
    private final TextArea text;
    private final Checkbox auto;
    private final ByteStatistics counter;
    private final ParallelPortDisplay owner;
    private Thread thr;
    private final Color onColor;
    private final Color offColor;
    private boolean first = true;
    static final String testString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ\r\nabcdefghijklmnopqrstuvwxyz\r\n1234567890\r\n";

    public Transmitter(ParallelPortDisplay owner, int rows, int columns) {
        this.owner = owner;
        this.setLayout(new BorderLayout());
        this.p = new Panel();
        this.p.setLayout(new FlowLayout());
        this.p1 = new Panel();
        this.p1.setLayout(new BorderLayout());
        this.p1.add("West", new Label("Auto Transmit"));
        this.auto = new Checkbox();
        this.auto.addItemListener(this);
        this.p1.add("East", this.auto);
        this.p.add(this.p1);
        this.add("North", this.p);
        this.text = new TextArea(rows, columns);
        this.text.append("Type here");
        this.text.addTextListener(this);
        this.add("Center", this.text);
        this.counter = new ByteStatistics("Bytes Sent", 10, owner.port, false);
        this.add("South", this.counter);
        this.thr = null;
        this.onColor = Color.green;
        this.offColor = Color.black;
    }

    public void setPort(ParallelPort port) {
        this.counter.setPort(port);
    }

    public void showValues() {
        this.counter.showValues();
    }

    public void clearValues() {
        this.counter.clearValues();
    }

    public void setBitsPerCharacter(int bitsPerCharacter) {
        this.counter.setBitsPerCharacter(bitsPerCharacter);
    }

    @Override
    public void textValueChanged(TextEvent event) {
        if (this.first && this.text.getCaretPosition() > 0) {
            this.first = false;
            this.text.replaceRange("", 0, this.text.getCaretPosition() - 1);
        }

        if (!this.first) {
            this.sendData();
        }

    }

    @Override
    public void run() {
        this.sendData();
    }

    public void sendString(String string) {
        int length = string.length();
        if (length > 0) {
            this.owner.ctlSigs.BE = false;

            try {
                this.owner.out.write(string.getBytes());
                this.counter.incrementValue(length);
                this.owner.ctlSigs.showValues();
                this.owner.ctlSigs.showErrorValues();
            } catch (IOException e) {
                if (this.owner.open) {
                    System.out.println(this.owner.port.getName() + ": Cannot write to output stream");
                    this.auto.setState(false);
                }
            }
        }
    }

    private void sendData() {
        if (this.owner.open && this.auto.getState()) {
            while (this.owner.open && this.auto.getState()) {
                this.sendString(testString);
            }
        } else {
            String text = this.text.getText();
            this.sendString(text);
            this.text.setText("");
        }
    }

    @Override
    public void itemStateChanged(ItemEvent event) {
        if (this.auto.getState() && this.thr == null && this.owner.open) {
            this.auto.setForeground(this.onColor);
            this.startTransmit();
        } else {
            this.stopTransmit();
        }
    }

    private void startTransmit() {
        if (this.owner.open && this.thr == null) {
            this.counter.resetRate();
            this.thr = new Thread(this, "Xmt " + this.owner.port.getName());
            this.thr.start();
        }
    }

    public void stopTransmit() {
        this.thr = null;
        this.auto.setState(false);
        this.auto.setForeground(this.offColor);
    }
}
