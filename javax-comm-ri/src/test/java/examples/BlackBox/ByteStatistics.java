package examples.BlackBox;

import java.awt.BorderLayout;
import java.awt.Panel;
import javax.comm.SerialPort;


public class ByteStatistics extends Panel {

    private final BufferSize buffer;
    private final ByteCounter counter;
    private final ByteCounter rate;
    private long lastTime;
    private long lastBaudRate;
    private long lastCount;
    private int bitsPerCharacter;
    private final boolean avgRate;
    private final boolean inputBuffer;
    private SerialPort port;

    public ByteStatistics(String label, int columnSize, SerialPort port, boolean inputBuffer, boolean avgRate) {
        this.inputBuffer = inputBuffer;
        this.setLayout(new BorderLayout());
        this.counter = new ByteCounter(label, columnSize);
        this.add("West", this.counter);
        this.rate = new ByteCounter("Baud Rate", 6);
        this.add("East", this.rate);
        this.buffer = new BufferSize(6, port, inputBuffer);
        this.add("Center", this.buffer);
        this.setBitsPerCharacter(10);
        this.setPort(port);
        this.lastTime = 0L;
        this.lastCount = 0L;
        this.lastBaudRate = 0L;
        this.avgRate = avgRate;
    }

    public ByteStatistics(String label, int columnSize, SerialPort port, boolean inputBuffer) {
        this(label, columnSize, port, inputBuffer, true);
    }

    public void setPort(SerialPort port) {
        this.port = port;
        this.buffer.setPort(port);
    }

    public void setBitsPerCharacter(int bitsPerCharacter) {
        this.bitsPerCharacter = bitsPerCharacter;
    }

    public void showValues() {
        this.buffer.showValue();
    }

    public void clearValues() {
        this.buffer.setValue(0);
        this.counter.setValue(0L);
        this.rate.setValue(0L);
    }

    public long getValue() {
        return this.counter.getValue();
    }

    public void setValue(long value) {
        if (value == 0L) {
            this.resetRate();
        }

        this.counter.setValue(value);
        this.setRate();
    }

    public void incrementValue(long increment) {
        this.counter.incrementValue(increment);
        this.setRate();
    }

    public void resetRate() {
        this.lastTime = 0L;
        this.lastBaudRate = 0L;
    }

    private void setRate() {
        long current = System.currentTimeMillis();
        long value = this.counter.getValue();
        if (this.rate.getValue() == 0L && this.lastBaudRate != 0L) {
            this.resetRate();
        }

        if (this.lastTime != 0L && value != 0L && value >= this.lastCount) {
            if (current > this.lastTime) {
                long valueL = (value - this.lastCount) * (long) this.bitsPerCharacter * 1000L / (current - this.lastTime);
                if (this.avgRate) {
                    if (this.inputBuffer && valueL < 10L) {
                        this.resetRate();
                    }
                } else {
                    this.lastCount = value;
                    this.lastTime = current;
                }

                this.rate.setValue((int) valueL);
                this.lastBaudRate = valueL;
            }
        } else {
            this.lastTime = current;
            this.lastCount = value;
        }
    }
}
