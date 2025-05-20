import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.TooManyListenersException;
import javax.comm.SerialPort;
import javax.comm.SerialPortEventListener;
import javax.comm.UnsupportedCommOperationException;


class NullSerialPort extends SerialPort {

    private InputStream ins;
    private OutputStream outs;
    private int rcvThreshold = -1;
    int rcvTimeout = -1;
    private boolean framing = false;
    private int framingByte;
    boolean framingByteReceived;
    private int baudrate;
    private int parity;
    private int dataBits;
    private int stopBits;
    private int flowcontrol;
    private boolean dtr = true;
    private boolean rts = true;
    private boolean closed = false;

    NullSerialPort(String var1) throws IOException {
        this.name = var1;
    }

    public InputStream getInputStream() throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.ins;
        }
    }

    public OutputStream getOutputStream() throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.outs;
        }
    }

    public void enableReceiveThreshold(int var1) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvThreshold = var1;
        }
    }

    public void disableReceiveThreshold() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvThreshold = -1;
        }
    }

    public boolean isReceiveThresholdEnabled() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvThreshold != -1;
        }
    }

    public int getReceiveThreshold() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvThreshold;
        }
    }

    public void enableReceiveTimeout(int rcvTimeout) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvTimeout = rcvTimeout;
        }
    }

    public void disableReceiveTimeout() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvTimeout = -1;
        }
    }

    public int getReceiveTimeout() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvTimeout;
        }
    }

    public boolean isReceiveTimeoutEnabled() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvTimeout != -1;
        }
    }

    public void disableReceiveFraming() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.framing = false;
        }
    }

    public void enableReceiveFraming(int framingByte) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.framing = true;
            this.framingByte = framingByte & 255;
        }
    }

    public int getReceiveFramingByte() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.framingByte;
        }
    }

    public boolean isReceiveFramingEnabled() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.framing;
        }
    }

    public void setInputBufferSize(int var1) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public int getInputBufferSize() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return 0;
        }
    }

    public void setOutputBufferSize(int size) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public int getOutputBufferSize() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return 0;
        }
    }

    public int getBaudRate() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.baudrate;
        }
    }

    public int getDataBits() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.dataBits;
        }
    }

    public int getStopBits() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.stopBits;
        }
    }

    public int getParity() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.parity;
        }
    }

    public void setFlowControlMode(int flowcontrol) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.flowcontrol = flowcontrol;
        }
    }

    public int getFlowControlMode() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.flowcontrol;
        }
    }

    public void setSerialPortParams(int baudrate, int dataBits, int stopBits, int parity) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.baudrate = baudrate;
            this.parity = parity;
            this.dataBits = dataBits;
            this.stopBits = stopBits;
        }
    }

    public void sendBreak(int millis) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public void setDTR(boolean dtr) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else if ((this.flowcontrol & 1) != 1) {
            this.dtr = dtr;
        }
    }

    public boolean isDTR() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.dtr;
        }
    }

    public void setRTS(boolean rts) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else if ((this.flowcontrol & 1) == 1) {
            throw new IllegalStateException("Cannot modify RTS when Hardware flowcontrol is on.");
        } else {
            this.rts = rts;
        }
    }

    public boolean isRTS() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rts;
        }
    }

    public boolean isCTS() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return true;
        }
    }

    public boolean isDSR() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return true;
        }
    }

    public boolean isRI() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return false;
        }
    }

    public boolean isCD() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return true;
        }
    }

    public synchronized void addEventListener(SerialPortEventListener lsnr) throws TooManyListenersException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void removeEventListener() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnDataAvailable(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnOutputEmpty(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnCTS(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnDSR(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnCarrierDetect(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnRingIndicator(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnOverrunError(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnParityError(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnFramingError(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    public synchronized void notifyOnBreakInterrupt(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    protected void finalize() throws Throwable {
    }

    public void close() {
        this.closed = true;
        super.close();
    }
}
