import java.awt.BorderLayout;
import java.awt.Panel;
import javax.comm.ParallelPort;


public class ByteStatistics extends Panel {

    private BufferSize buffer;
    private ByteCounter counter;
    private ByteCounter rate;
    private long lastTime;
    private long lastBaudRate;
    private long lastCount;
    private int bitsPerCharacter;
    private boolean avgRate;
    private boolean inputBuffer;
    private ParallelPort port;

    public ByteStatistics(String var1, int var2, ParallelPort var3, boolean var4, boolean var5) {
        this.inputBuffer = var4;
        this.setLayout(new BorderLayout());
        this.counter = new ByteCounter(var1, var2);
        this.add("West", this.counter);
        this.rate = new ByteCounter("Baud Rate", 6);
        this.add("East", this.rate);
        this.buffer = new BufferSize(6, var3, var4);
        this.add("Center", this.buffer);
        this.setBitsPerCharacter(10);
        this.setPort(var3);
        this.lastTime = 0L;
        this.lastCount = 0L;
        this.lastBaudRate = 0L;
        if (var5) {
            this.avgRate = true;
        } else {
            this.avgRate = false;
        }

    }

    public ByteStatistics(String var1, int var2, ParallelPort var3, boolean var4) {
        this(var1, var2, var3, var4, true);
    }

    public void setPort(ParallelPort var1) {
        this.port = var1;
        this.buffer.setPort(var1);
    }

    public void setBitsPerCharacter(int var1) {
        this.bitsPerCharacter = var1;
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

    public void setValue(long var1) {
        if (var1 == 0L) {
            this.resetRate();
        }

        this.counter.setValue(var1);
        this.setRate();
    }

    public void incrementValue(long var1) {
        this.counter.incrementValue(var1);
        this.setRate();
    }

    public void resetRate() {
        this.lastTime = 0L;
        this.lastBaudRate = 0L;
    }

    private void setRate() {
        long var3 = System.currentTimeMillis();
        long var5 = this.counter.getValue();
        if (this.rate.getValue() == 0L && this.lastBaudRate != 0L) {
            this.resetRate();
        }

        if (this.lastTime != 0L && var5 != 0L && var5 >= this.lastCount) {
            if (var3 > this.lastTime) {
                long var1 = (var5 - this.lastCount) * (long) this.bitsPerCharacter * 1000L / (var3 - this.lastTime);
                if (this.avgRate) {
                    if (this.inputBuffer && var1 < 10L) {
                        this.resetRate();
                    }
                } else {
                    this.lastCount = var5;
                    this.lastTime = var3;
                }

                this.rate.setValue((long) ((int) var1));
                this.lastBaudRate = var1;
            }
        } else {
            this.lastTime = var3;
            this.lastCount = var5;
        }

    }
}
