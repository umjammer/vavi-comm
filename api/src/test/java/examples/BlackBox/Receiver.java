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

    public Receiver(SerialPortDisplay owner, int var2, int var3) {
        this.owner = owner;
        this.buffer = new byte[2048];
        this.setLayout(new BorderLayout());
        this.options = new ReceiveOptions(owner.getPort());
        this.add("North", this.options);
        this.counter = new ByteStatistics("Bytes Received", 10, owner.getPort(), true);
        this.add("South", this.counter);
        this.text = new TextArea(var2, var3);
        this.add("Center", this.text);
        this.textCount = 0;
        this.delay = 0;
    }

    public Receiver(SerialPortDisplay owner, int var2, int var3, int var4) {
        this(owner, var2, var3);
        this.delay = var4;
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

    public void setBitsPerCharacter(int var1) {
        this.counter.setBitsPerCharacter(var1);
    }

    @Override
    public void run() {
        while (this.owner.open) {
            try {
                synchronized (this) {
                    this.wait(10000L);
                }
            } catch (InterruptedException var4) {
            }

            if (this.owner.ctlSigs.DA) {
                this.readData();
            }
        }

    }

    private String displayText(byte[] var1, int var2) {
        if (this.textCount > 5000) {
            this.text.setText("");
            this.textCount = 0;
        }

        byte[] var6 = new byte[var2 * 4];
        int var4 = 0;

        int var5;
        for (var5 = 0; var4 < var2; ++var4) {
            if (Character.isISOControl((char) var1[var4]) && !Character.isWhitespace((char) var1[var4])) {
                var6[var5++] = 60;
                var6[var5++] = 94;
                var6[var5++] = (byte) (var1[var4] + 64);
                var6[var5++] = 62;
            } else {
                var6[var5++] = var1[var4];
            }
        }

        String var3 = new String(var6, 0, var5);
        this.text.append(var3);
        this.counter.incrementValue(var2);
        this.textCount += var2;
        return var3;
    }

    public void readData() {
label43:
        while (true) {
            try {
                if (this.owner.open && this.owner.in.available() > 0) {
                    int var2 = this.owner.in.read(this.buffer);
                    if (var2 > 0) {
                        if (var2 > this.buffer.length) {
                            System.out.println(this.owner.getPort().getName() + ": Input buffer overflow!");
                        }

                        String var1 = this.displayText(this.buffer, var2);
                        if (this.owner.lineMonitor) {
                            this.owner.transmitter.sendString(var1);
                        }
                    }

                    if (this.delay <= 0) {
                        continue;
                    }

                    long var3 = System.currentTimeMillis() + (long) this.delay;
                    long var5 = 0L;

                    while (true) {
                        if (var5 >= var3) {
                            continue label43;
                        }

                        try {
                            Thread.sleep(this.delay);
                        } catch (InterruptedException var8) {
                        }

                        var5 = System.currentTimeMillis();
                    }
                }

                this.owner.ctlSigs.DA = false;
                this.owner.ctlSigs.showErrorValues();
            } catch (IOException var9) {
                System.out.println(this.owner.getPort().getName() + ": Cannot read input stream");
            }

            return;
        }
    }
}
