package examples.NullDriver;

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

    NullSerialPort(String name) throws IOException {
        this.name = name;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.ins;
        }
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.outs;
        }
    }

    @Override
    public void enableReceiveThreshold(int thresh) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvThreshold = thresh;
        }
    }

    @Override
    public void disableReceiveThreshold() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvThreshold = -1;
        }
    }

    @Override
    public boolean isReceiveThresholdEnabled() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvThreshold != -1;
        }
    }

    @Override
    public int getReceiveThreshold() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvThreshold;
        }
    }

    @Override
    public void enableReceiveTimeout(int rcvTimeout) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvTimeout = rcvTimeout;
        }
    }

    @Override
    public void disableReceiveTimeout() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.rcvTimeout = -1;
        }
    }

    @Override
    public int getReceiveTimeout() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvTimeout;
        }
    }

    @Override
    public boolean isReceiveTimeoutEnabled() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rcvTimeout != -1;
        }
    }

    @Override
    public void disableReceiveFraming() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.framing = false;
        }
    }

    @Override
    public void enableReceiveFraming(int framingByte) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.framing = true;
            this.framingByte = framingByte & 255;
        }
    }

    @Override
    public int getReceiveFramingByte() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.framingByte;
        }
    }

    @Override
    public boolean isReceiveFramingEnabled() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.framing;
        }
    }

    @Override
    public void setInputBufferSize(int size) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public int getInputBufferSize() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return 0;
        }
    }

    @Override
    public void setOutputBufferSize(int size) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public int getOutputBufferSize() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return 0;
        }
    }

    @Override
    public int getBaudRate() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.baudrate;
        }
    }

    @Override
    public int getDataBits() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.dataBits;
        }
    }

    @Override
    public int getStopBits() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.stopBits;
        }
    }

    @Override
    public int getParity() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.parity;
        }
    }

    @Override
    public void setFlowControlMode(int flowcontrol) throws UnsupportedCommOperationException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            this.flowcontrol = flowcontrol;
        }
    }

    @Override
    public int getFlowControlMode() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.flowcontrol;
        }
    }

    @Override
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

    @Override
    public void sendBreak(int millis) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public void setDTR(boolean dtr) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else if ((this.flowcontrol & 1) != 1) {
            this.dtr = dtr;
        }
    }

    @Override
    public boolean isDTR() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.dtr;
        }
    }

    @Override
    public void setRTS(boolean rts) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else if ((this.flowcontrol & 1) == 1) {
            throw new IllegalStateException("Cannot modify RTS when Hardware flowcontrol is on.");
        } else {
            this.rts = rts;
        }
    }

    @Override
    public boolean isRTS() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return this.rts;
        }
    }

    @Override
    public boolean isCTS() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return true;
        }
    }

    @Override
    public boolean isDSR() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return true;
        }
    }

    @Override
    public boolean isRI() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return false;
        }
    }

    @Override
    public boolean isCD() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        } else {
            return true;
        }
    }

    @Override
    public synchronized void addEventListener(SerialPortEventListener lsnr) throws TooManyListenersException {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void removeEventListener() {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnDataAvailable(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnOutputEmpty(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnCTS(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnDSR(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnCarrierDetect(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnRingIndicator(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnOverrunError(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnParityError(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnFramingError(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public synchronized void notifyOnBreakInterrupt(boolean enable) {
        if (this.closed) {
            throw new IllegalStateException("Port Closed");
        }
    }

    @Override
    public void close() {
        this.closed = true;
        super.close();
    }
}
