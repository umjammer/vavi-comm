/*
 * Copyright (c) 2004 Sun Microsystems, Inc.,4150 Network Circle, Santa Clara, California95054, U.S.A. All rights reserved.
 *
 * U.S. Government Rights - Commercial software. Government users are subject to the Sun
 * Microsystems, Inc. standard license agreement and applicable provisions of the FAR and
 * its supplements.
 *
 * Use is subject to license terms.
 *
 * Parts of the product may be derived from Berkeley BSD systems, licensed from the Univ
 * ersity of California. UNIX is a registered trademark in the U.S. and in other countri
 * es, exclusively licensed through X/Open Company, Ltd.
 *
 * Sun, Sun Microsystems, the Sun logo, Java and Jini are trademarks or registered trade
 * marks of Sun Microsystems, Inc. in the U.S. and other countries.
 *
 *
 * FRENCH COPYRIGHT:
 * Copyright <A9> 2004 Sun Microsystems, Inc., 4150 Network Circle, Santa Clara, Califor
 * nia 95054, Etats-Unis. Tous droits rservs.
 *
 * L'utilisation est soumise aux termes de la Licence.
 *
 * Des parties de ce produit pourront tre drives des systmes Berkeley BS
 * D licenci<E9>s par l'Universit<E9> de Californie. UNIX est une marque dpose a
 * ux Etats-Unis et dans d'autres pays et licenci<E9>e exclusivement par X/Open Company,
 * Ltd.
 *
 * Sun, Sun Microsystems, le logo Sun, Java et Jini sont des marques de fabrique ou des
 * marques dposes de Sun Microsystems, Inc. aux Etats-Unis et dans d'autres pays
 */

package com.sun.comm;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.TooManyListenersException;
import javax.comm.SerialPort;
import javax.comm.SerialPortEvent;
import javax.comm.SerialPortEventListener;
import javax.comm.UnsupportedCommOperationException;

import static java.lang.System.getLogger;


public class LinuxSerial extends SerialPort {

    private static final Logger logger = getLogger(LinuxSerial.class.getName());

    private int port_fd = 0;
    private int rcvThreshold = -1;
    private int rcvTimeout = -1;
    private int framing_byte = -1;
    private int ibuffer_size = 1024;
    private int obuffer_size = 1024;
    private SerialPortEventListener listener = null;
    private SSCheckStatusThread checkStatus = null;
    private SSReaderThread readerThread = null;
    private SSInputStream inputStream = null;
    private SSOutputStream outputStream = null;
    private int baud = 9600;
    private int databits = 8;
    private int parity = 0;
    private int stopbits = 1;
    private int flowcontrol = 0;
    private boolean portInError = false;
    private boolean write_finished_flag = false;
    private final Object write_finished_flag_lock = new Object();
    private static final int STATUS_DTR = 1;
    private static final int STATUS_RTS = 2;
    private static final int STATUS_CTS = 4;
    private static final int STATUS_DSR = 8;
    private static final int STATUS_RI = 16;
    private static final int STATUS_CD = 32;
    private static final int STATUS_DATA_AVAIL = 1;
    private static final int STATUS_OUTPUTEMPTY = 2;
    private int notificationMask = 0;
    private static final int NOTIFY_DataAvailable = 1;
    private static final int NOTIFY_OutputEmpty = 2;
    private static final int NOTIFY_CTS = 4;
    private static final int NOTIFY_DSR = 8;
    private static final int NOTIFY_RingIndicator = 16;
    private static final int NOTIFY_CarrierDetect = 32;
    private static final int NOTIFY_OverrunError = 64;
    private static final int NOTIFY_ParityError = 128;
    private static final int NOTIFY_FramingError = 256;
    private static final int NOTIFY_BreakInterrupt = 512;

    public LinuxSerial(String theName) throws IOException {
        this.name = theName;
        if (this.port_fd == 0) {
            String portName = Portmapping.translatePortname(theName);
            if (System.getProperty("debug_portmap") != null) {
                System.err.println("LinuxSerial(" + theName + ") = " + portName);
            }

            try {
                this.port_fd = this.nativeOpenPort(portName);
            } catch (IOException var5) {
                throw new IOException("  Error opening \"" + portName + "\"\n  " + var5.getMessage());
            }

            try {
                this.nativeSetSerialPortParams(this.port_fd, this.baud, this.databits, this.stopbits, this.parity, this.flowcontrol);
            } catch (Exception ignored) {
            }

            this.readerThread = new SSReaderThread();
            this.readerThread.start();
        }
    }

    private native int nativeOpenPort(String var1) throws IOException;

    @Override
    public int getBaudRate() {
        if (this.port_fd != 0) {
            return this.nativeGetBaudRate(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native int nativeGetBaudRate(int var1);

    @Override
    public int getDataBits() {
        if (this.port_fd != 0) {
            return this.nativeGetDataBits(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native int nativeGetDataBits(int var1);

    @Override
    public int getStopBits() {
        if (this.port_fd != 0) {
            return this.nativeGetStopBits(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native int nativeGetStopBits(int var1);

    @Override
    public int getParity() {
        if (this.port_fd != 0) {
            return this.nativeGetParity(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native int nativeGetParity(int var1);

    @Override
    public void sendBreak(int millis) {
        if (this.port_fd != 0) {
            this.nativeSendBreak(this.port_fd, millis);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native void nativeSendBreak(int var1, int var2);

    @Override
    public int getFlowControlMode() {
        if (this.port_fd != 0) {
            return this.nativeGetFlowControlMode(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native int nativeGetFlowControlMode(int var1);

    @Override
    public int getInputBufferSize() {
        return this.ibuffer_size;
    }

    @Override
    public void setInputBufferSize(int size) {
        this.ibuffer_size = size;
    }

    @Override
    public int getOutputBufferSize() {
        return this.obuffer_size;
    }

    @Override
    public void disableReceiveTimeout() {
        if (this.port_fd == 0) {
            throw new IllegalStateException("This port has not been opened yet");
        } else {
            this.rcvTimeout = -1;
        }
    }

    @Override
    public void enableReceiveTimeout(int rcvTimeout) throws UnsupportedCommOperationException {
        if (this.port_fd == 0) {
            throw new IllegalStateException("This port has not been opened yet");
        } else if (rcvTimeout < 0) {
            throw new UnsupportedCommOperationException("This timeout value is not supported");
        } else {
            this.rcvTimeout = rcvTimeout;
        }
    }

    @Override
    public int getReceiveTimeout() {
        return this.rcvTimeout;
    }

    @Override
    public boolean isReceiveTimeoutEnabled() {
        return this.rcvTimeout != -1;
    }

    @Override
    public void setOutputBufferSize(int size) {
        this.obuffer_size = size;
    }

    @Override
    public boolean isCD() {
        if (this.port_fd != 0) {
            return (this.nativeGetStatusFlags(this.port_fd) & 32) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isCTS() {
        if (this.port_fd != 0) {
            return (this.nativeGetStatusFlags(this.port_fd) & 4) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isDSR() {
        if (this.port_fd != 0) {
            return (this.nativeGetStatusFlags(this.port_fd) & 8) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isDTR() {
        if (this.port_fd != 0) {
            return (this.nativeGetStatusFlags(this.port_fd) & 1) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isRI() {
        if (this.port_fd != 0) {
            return (this.nativeGetStatusFlags(this.port_fd) & 16) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isRTS() {
        if (this.port_fd != 0) {
            return (this.nativeGetStatusFlags(this.port_fd) & 2) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native int nativeGetStatusFlags(int var1);

    @Override
    public void setDTR(boolean dtr) {
        if (this.port_fd != 0) {
            this.nativeSetDTR(this.port_fd, dtr);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native void nativeSetDTR(int var1, boolean var2);

    @Override
    public void setRTS(boolean rts) {
        if (this.port_fd != 0) {
            this.nativeSetRTS(this.port_fd, rts);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native void nativeSetRTS(int var1, boolean var2);

    @Override
    public boolean isReceiveFramingEnabled() {
        return this.framing_byte != -1;
    }

    @Override
    public void enableReceiveFraming(int framingByte) throws UnsupportedCommOperationException {
        if (this.port_fd != 0) {
            this.framing_byte = framingByte & 255;
            this.nativeSetFramingByte(this.port_fd, this.framing_byte);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public void disableReceiveFraming() {
        this.framing_byte = -1;
        if (this.port_fd != 0) {
            this.nativeSetFramingByte(this.port_fd, this.framing_byte);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public int getReceiveFramingByte() {
        return this.framing_byte;
    }

    private native void nativeSetFramingByte(int var1, int var2);

    @Override
    public boolean isReceiveThresholdEnabled() {
        return this.rcvThreshold >= 0;
    }

    @Override
    public void enableReceiveThreshold(int thresh) throws UnsupportedCommOperationException {
        if (thresh < 0) {
            throw new UnsupportedCommOperationException("This threshold value is not supported");
        } else if (this.port_fd != 0) {
            this.rcvThreshold = thresh;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public void disableReceiveThreshold() {
        if (this.port_fd <= 0) {
            throw new IllegalStateException("This port has not been opened yet");
        } else {
            this.rcvThreshold = -1;
        }
    }

    @Override
    public int getReceiveThreshold() {
        return this.rcvThreshold;
    }

    @Override
    public void setSerialPortParams(int baudrate, int dataBits, int stopBits, int parity) throws UnsupportedCommOperationException {
        if (dataBits >= 5 && dataBits <= 8) {
            if (stopBits != 1 && stopBits != 2 && stopBits != 3) {
                throw new UnsupportedCommOperationException("Unsupported number of stopbits");
            } else if (parity != 2 && parity != 1 && parity != 0) {
                throw new UnsupportedCommOperationException("Unsupported parity value");
            } else if (this.port_fd != 0) {
                this.nativeSetSerialPortParams(this.port_fd, baudrate, dataBits, stopBits, parity, this.flowcontrol);
                this.baud = baudrate;
                this.databits = dataBits;
                this.stopbits = stopBits;
                this.parity = parity;
            } else {
                throw new IllegalStateException("This port has not been opened yet");
            }
        } else {
            throw new UnsupportedCommOperationException("Unsupported number of databits");
        }
    }

    private native void nativeSetSerialPortParams(int var1, int var2, int var3, int var4, int var5, int var6);

    @Override
    public void setFlowControlMode(int flowcontrol) throws UnsupportedCommOperationException {
        if (this.port_fd != 0) {
            if ((flowcontrol & 3) != 0 && (flowcontrol & 12) != 0) {
                throw new UnsupportedCommOperationException("Cannot mix hardware and software flow control");
            } else {
                try {
                    this.nativeSetSerialPortParams(this.port_fd, this.baud, this.databits, this.stopbits, this.parity, flowcontrol);
                    this.flowcontrol = flowcontrol;
                } catch (Exception var3) {
                    logger.log(Level.ERROR, var3.getMessage(), var3);
                }
            }
        } else {
            throw new UnsupportedCommOperationException("This port has not been opened yet");
        }
    }

    @Override
    public void notifyOnBreakInterrupt(boolean enable) {
        this.notificationMask &= -513;
        if (enable) {
            this.notificationMask |= 512;
        }
    }

    @Override
    public void notifyOnCarrierDetect(boolean enable) {
        this.notificationMask &= -33;
        if (enable) {
            this.notificationMask |= 32;
        }
    }

    @Override
    public void notifyOnCTS(boolean enable) {
        this.notificationMask &= -5;
        if (enable) {
            this.notificationMask |= 4;
        }
    }

    @Override
    public void notifyOnDataAvailable(boolean enable) {
        this.notificationMask &= -2;
        if (enable) {
            this.notificationMask |= 1;
        }
    }

    @Override
    public void notifyOnDSR(boolean enable) {
        this.notificationMask &= -9;
        if (enable) {
            this.notificationMask |= 8;
        }
    }

    @Override
    public void notifyOnFramingError(boolean enable) {
        this.notificationMask &= -257;
        if (enable) {
            this.notificationMask |= 256;
        }
    }

    @Override
    public void notifyOnOutputEmpty(boolean enable) {
        this.notificationMask &= -3;
        if (enable) {
            this.notificationMask |= 2;
        }
    }

    @Override
    public void notifyOnOverrunError(boolean enable) {
        this.notificationMask &= -65;
        if (enable) {
            this.notificationMask |= 64;
        }
    }

    @Override
    public void notifyOnParityError(boolean enable) {
        this.notificationMask &= -129;
        if (enable) {
            this.notificationMask |= 128;
        }
    }

    @Override
    public void notifyOnRingIndicator(boolean enable) {
        this.notificationMask &= -17;
        if (enable) {
            this.notificationMask |= 16;
        }
    }

    @Override
    public void close() {
        if (this.port_fd == 0) {
            super.close();
        } else {
            try {
                this.nativeClosePort(this.port_fd);
                this.port_fd = 0;
            } catch (Exception var5) {
                logger.log(Level.ERROR, var5.getMessage(), var5);
            } finally {
                super.close();
            }
        }
    }

    private native void nativeClosePort(int var1);

    private native int nativeAvailable(int var1);

    private native int nativeRead(int var1, byte[] var2, int var3, int var4, int var5, int var6);

    private native int nativeWrite(int var1, byte[] var2, int var3, int var4);

    private native int nativeFlush(int var1);

    private native void nativeWaitForEvent(int var1);

    private native int nativeCheckBreak(int var1);

    private native int nativeCheckParityErrors(int var1);

    @Override
    public void addEventListener(SerialPortEventListener lsnr) throws TooManyListenersException {
        if (this.port_fd != 0) {
            if (this.listener != null) {
                throw new TooManyListenersException("Only one listener is allowed");
            } else {
                this.listener = lsnr;
                if (this.checkStatus == null) {
                    this.checkStatus = new SSCheckStatusThread();
                }

                this.checkStatus.start();
            }
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public void removeEventListener() {
        this.listener = null;
        this.port_fd = 0;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        if (this.port_fd != 0) {
            if (this.inputStream == null) {
                this.inputStream = new SSInputStream();
            }

            return this.inputStream;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        if (this.port_fd != 0) {
            if (this.outputStream == null) {
                this.outputStream = new SSOutputStream();
            }

            return this.outputStream;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private native int nativeReaderThread(int var1);

    static {
        System.loadLibrary("LinuxSerialParallel");
    }

    private class SSReaderThread extends Thread {

        private SSReaderThread() {
        }

        @Override
        public void run() {
            if (LinuxSerial.this.nativeReaderThread(LinuxSerial.this.port_fd) < 0) {
                synchronized (LinuxSerial.this) {
                    LinuxSerial.this.portInError = true;
                }
            }

        }

        // $FF: synthetic method
        SSReaderThread(Object x1) {
            this();
        }
    }

    private class SSCheckStatusThread extends Thread {

        private boolean lastCD;
        private boolean lastRI;
        private boolean lastCTS;
        private boolean lastDSR;
        private boolean lastOE;
        private boolean lastPE;
        private boolean lastFE;
        private boolean lastBI;

        private SSCheckStatusThread() {
        }

        @Override
        public void run() {
            this.lastCD = LinuxSerial.this.isCD();
            this.lastRI = LinuxSerial.this.isRI();
            this.lastDSR = LinuxSerial.this.isDSR();
            this.lastCTS = LinuxSerial.this.isCTS();

            while (LinuxSerial.this.port_fd != 0) {
                LinuxSerial.this.nativeWaitForEvent(LinuxSerial.this.port_fd);
                if (LinuxSerial.this.port_fd == 0) {
                    break;
                }

                if (LinuxSerial.this.nativeAvailable(LinuxSerial.this.port_fd) > 0) {
                    this.RaiseEvent(LinuxSerial.this.notificationMask, 1, 1, false, true);
                }

                if (LinuxSerial.this.port_fd == 0) {
                    break;
                }

                synchronized (LinuxSerial.this.write_finished_flag_lock) {
                    if (LinuxSerial.this.write_finished_flag) {
                        LinuxSerial.this.write_finished_flag = false;
                        this.RaiseEvent(LinuxSerial.this.notificationMask, 2, 2, false, true);
                    }
                }

                if (LinuxSerial.this.port_fd == 0) {
                    break;
                }

                int nbrks;
                if ((nbrks = LinuxSerial.this.nativeCheckBreak(LinuxSerial.this.port_fd)) > 0) {
                    while (nbrks-- > 0) {
                        this.RaiseEvent(LinuxSerial.this.notificationMask, 512, 10, false, true);
                        if (LinuxSerial.this.port_fd == 0) {
                            break;
                        }
                    }
                }

                int npar;
                if ((npar = LinuxSerial.this.nativeCheckParityErrors(LinuxSerial.this.port_fd)) > 0) {
                    while (npar-- > 0) {
                        this.RaiseEvent(LinuxSerial.this.notificationMask, 128, 8, false, true);
                        if (LinuxSerial.this.port_fd == 0) {
                            break;
                        }
                    }
                }

                int statusFlag = LinuxSerial.this.nativeGetStatusFlags(LinuxSerial.this.port_fd);
                boolean newCD = (statusFlag & 32) > 0;
                boolean newDSR = (statusFlag & 8) > 0;
                boolean newCTS = (statusFlag & 4) > 0;
                boolean newRI = (statusFlag & 16) > 0;
                if (newCD != this.lastCD) {
                    this.RaiseEvent(LinuxSerial.this.notificationMask, 32, 6, this.lastCD, newCD);
                    this.lastCD = newCD;
                }

                if (LinuxSerial.this.port_fd == 0) {
                    break;
                }

                if (newDSR != this.lastDSR) {
                    this.RaiseEvent(LinuxSerial.this.notificationMask, 8, 4, this.lastDSR, newDSR);
                    this.lastDSR = newDSR;
                }

                if (LinuxSerial.this.port_fd == 0) {
                    break;
                }

                if (newCTS != this.lastCTS) {
                    this.RaiseEvent(LinuxSerial.this.notificationMask, 4, 3, this.lastCTS, newCTS);
                    this.lastCTS = newCTS;
                }

                if (LinuxSerial.this.port_fd == 0) {
                    break;
                }

                if (newRI != this.lastRI) {
                    this.RaiseEvent(LinuxSerial.this.notificationMask, 16, 5, this.lastRI, newRI);
                    this.lastRI = newRI;
                }

                if (LinuxSerial.this.port_fd == 0) {
                    break;
                }
            }

        }

        private void RaiseEvent(int notificationMask, int event_notify_bit, int event, boolean lastValue, boolean newValue) {
            if (LinuxSerial.this.listener != null && lastValue != newValue && (notificationMask & event_notify_bit) != 0) {
                LinuxSerial.this.listener.serialEvent(new SerialPortEvent(LinuxSerial.this, event, lastValue, newValue));
            }

        }

        // $FF: synthetic method
        SSCheckStatusThread(Object x1) {
            this();
        }
    }

    public class SSOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            byte[] tmpbuf = new byte[] {(byte) b};
            this.write(tmpbuf, 0, 1);
        }

        @Override
        public void write(byte[] b, int offset, int len) throws IOException {
            int write_up_to = len;
            if (LinuxSerial.this.port_fd != 0) {
                if (b != null) {
                    if (len + offset > b.length) {
                        write_up_to = b.length - offset;
                    }

                    LinuxSerial.this.nativeWrite(LinuxSerial.this.port_fd, b, offset, write_up_to);
                    synchronized (LinuxSerial.this.write_finished_flag_lock) {
                        LinuxSerial.this.write_finished_flag = true;
                    }
                }

            } else {
                throw new IOException("This port has not been opened yet");
            }
        }

        @Override
        public void flush() throws IOException {
            if (LinuxSerial.this.port_fd != 0) {
                int statusx = LinuxSerial.this.nativeFlush(LinuxSerial.this.port_fd);
                if (statusx == -1) {
                    throw new IOException("Failed to flush OutputStream");
                }
            } else {
                throw new IOException("This port has not been opened yet");
            }
        }
    }

    public class SSInputStream extends InputStream {

        @Override
        public int available() throws IOException {
            if (LinuxSerial.this.portInError) {
                return Integer.MAX_VALUE;
            } else if (LinuxSerial.this.port_fd != 0) {
                return LinuxSerial.this.nativeAvailable(LinuxSerial.this.port_fd);
            } else {
                throw new IOException("This port has not been opened yet");
            }
        }

        @Override
        public int read(byte[] b, int offset, int len) throws IOException {
            int read_up_to = len;
            if (b == null) {
                throw new NullPointerException("input NullPointer in read");
            } else {
                if (len + offset > b.length) {
                    read_up_to = b.length - offset;
                }

                if (LinuxSerial.this.port_fd != 0) {
                    int status = LinuxSerial.this.nativeRead(LinuxSerial.this.port_fd, b, offset, read_up_to, LinuxSerial.this.rcvTimeout, LinuxSerial.this.rcvThreshold);
                    return status;
                } else {
                    throw new IOException("This port has not been opened yet");
                }
            }
        }

        @Override
        public int read() throws IOException {
            byte[] tmpbuf = new byte[1];
            synchronized (this) {
                if (LinuxSerial.this.portInError) {
                    this.close();
                    throw new IOException("Port closed due to error");
                }
            }

            if (LinuxSerial.this.port_fd != 0) {
                int ret = LinuxSerial.this.nativeRead(LinuxSerial.this.port_fd, tmpbuf, 0, 1, LinuxSerial.this.rcvTimeout, LinuxSerial.this.rcvThreshold);
                return ret == 1 ? tmpbuf[0] & 255 : -1;
            } else {
                throw new IOException("This port has not been opened yet");
            }
        }
    }
}
