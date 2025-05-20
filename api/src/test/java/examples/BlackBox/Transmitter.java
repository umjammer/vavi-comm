package examples.BlackBox;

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
import javax.comm.SerialPort;


public class Transmitter extends Panel implements TextListener, ItemListener, Runnable {

    private final Panel p;
    private final Panel p1;
    private final TextArea text;
    private final Checkbox auto;
    private final ByteStatistics counter;
    private final SerialPortDisplay owner;
    private Thread thr;
    private final Color onColor;
    private final Color offColor;
    private boolean first = true;
    static final String testString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ\r\nabcdefghijklmnopqrstuvwxyz\r\n1234567890\r\n";

    public Transmitter(SerialPortDisplay owner, int var2, int var3) {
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
        this.text = new TextArea(var2, var3);
        this.text.append("Type here");
        this.text.addTextListener(this);
        this.add("Center", this.text);
        this.counter = new ByteStatistics("Bytes Sent", 10, owner.getPort(), false);
        this.add("South", this.counter);
        this.thr = null;
        this.onColor = Color.green;
        this.offColor = Color.black;
    }

    public void setPort(SerialPort var1) {
        this.counter.setPort(var1);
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

    public void sendString(String var1) {
        int var2 = var1.length();
        if (var2 > 0) {
            this.owner.ctlSigs.BE = false;

            try {
                this.owner.out.write(var1.getBytes());
                this.counter.incrementValue(var2);
                this.owner.ctlSigs.showValues();
                this.owner.ctlSigs.showErrorValues();
            } catch (IOException var4) {
                if (this.owner.open) {
                    System.out.println(this.owner.getPort().getName() + ": Cannot write to output stream");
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
            String var1 = this.text.getText();
            this.sendString(var1);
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
            this.thr = new Thread(this, "Xmt " + this.owner.getPort().getName());
            this.thr.start();
        }
    }

    public void stopTransmit() {
        this.thr = null;
        this.auto.setState(false);
        this.auto.setForeground(this.offColor);
    }
}
