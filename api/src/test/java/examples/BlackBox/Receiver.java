package examples.BlackBox;

import java.awt.BorderLayout;
import java.awt.Panel;
import java.awt.TextArea;
import java.io.IOException;
import javax.comm.SerialPort;


public class Receiver extends Panel implements Runnable {

    private final TextArea text;
    private final ReceiveOptions options;
    private final ByteStatistics counter;
    private final SerialPortDisplay owner;
    private final byte[] buffer;
    private int textCount;
    private int delay;

    public Receiver(SerialPortDisplay owner, int rows, int columns) {
        this.owner = owner;
        this.buffer = new byte[2048];
        this.setLayout(new BorderLayout());
        this.options = new ReceiveOptions(owner.getPort());
        this.add("North", this.options);
        this.counter = new ByteStatistics("Bytes Received", 10, owner.getPort(), true);
        this.add("South", this.counter);
        this.text = new TextArea(rows, columns);
        this.add("Center", this.text);
        this.textCount = 0;
        this.delay = 0;
    }

    public Receiver(SerialPortDisplay owner, int rows, int columns, int delay) {
        this(owner, rows, columns);
        this.delay = delay;
    }

    public void setPort(SerialPort port) {
        this.counter.setPort(port);
        this.options.setPort(port);
    }

    public void showValues() {
        this.options.showValues();
        this.counter.showValues();
    }

    public void clearValues() {
        this.text.setText("");
        this.counter.clearValues();
        this.options.clearValues();
    }

    public void setBitsPerCharacter(int bitsPerCharacter) {
        this.counter.setBitsPerCharacter(bitsPerCharacter);
    }

    @Override
    public void run() {
        while (this.owner.open) {
            try {
                synchronized (this) {
                    this.wait(10000L);
                }
            } catch (InterruptedException e) {
            }

            if (this.owner.ctlSigs.DA) {
                this.readData();
            }
        }
    }

    private String displayText(byte[] source, int length) {
        if (this.textCount > 5000) {
            this.text.setText("");
            this.textCount = 0;
        }

        byte[] buf = new byte[length * 4];
        int i = 0;

        int p;
        for (p = 0; i < length; ++i) {
            if (Character.isISOControl((char) source[i]) && !Character.isWhitespace((char) source[i])) {
                buf[p++] = 60;
                buf[p++] = 94;
                buf[p++] = (byte) (source[i] + 64);
                buf[p++] = 62;
            } else {
                buf[p++] = source[i];
            }
        }

        String result = new String(buf, 0, p);
        this.text.append(result);
        this.counter.incrementValue(length);
        this.textCount += length;
        return result;
    }

    public void readData() {
label43:
        while (true) {
            try {
                if (this.owner.open && this.owner.in.available() > 0) {
                    int r = this.owner.in.read(this.buffer);
                    if (r > 0) {
                        if (r > this.buffer.length) {
                            System.out.println(this.owner.getPort().getName() + ": Input buffer overflow!");
                        }

                        String displayText = this.displayText(this.buffer, r);
                        if (this.owner.lineMonitor) {
                            this.owner.transmitter.sendString(displayText);
                        }
                    }

                    if (this.delay <= 0) {
                        continue;
                    }

                    long until = System.currentTimeMillis() + (long) this.delay;
                    long time = 0L;

                    while (true) {
                        if (time >= until) {
                            continue label43;
                        }

                        try {
                            Thread.sleep(this.delay);
                        } catch (InterruptedException e) {
                        }

                        time = System.currentTimeMillis();
                    }
                }

                this.owner.ctlSigs.DA = false;
                this.owner.ctlSigs.showErrorValues();
            } catch (IOException e) {
                System.out.println(this.owner.getPort().getName() + ": Cannot read input stream");
            }

            return;
        }
    }
}
