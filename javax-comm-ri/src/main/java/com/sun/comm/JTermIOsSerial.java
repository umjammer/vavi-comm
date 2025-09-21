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

import jtermios.JTermios;
import jtermios.Pollfd;
import jtermios.Termios;

import static com.sun.jna.platform.linux.Fcntl.O_CLOEXEC;
import static java.lang.Thread.sleep;
import static java.lang.System.getLogger;
import static jtermios.JTermios.B115200;
import static jtermios.JTermios.B9600;
import static jtermios.JTermios.CLOCAL;
import static jtermios.JTermios.CREAD;
import static jtermios.JTermios.CS5;
import static jtermios.JTermios.CS6;
import static jtermios.JTermios.CS7;
import static jtermios.JTermios.CS8;
import static jtermios.JTermios.CSIZE;
import static jtermios.JTermios.CSTOPB;
import static jtermios.JTermios.EINTR;
import static jtermios.JTermios.F_SETFL;
import static jtermios.JTermios.O_NOCTTY;
import static jtermios.JTermios.O_NONBLOCK;
import static jtermios.JTermios.O_RDWR;
import static jtermios.JTermios.PARENB;
import static jtermios.JTermios.PARODD;
import static jtermios.JTermios.TCIOFLUSH;
import static jtermios.JTermios.TCSANOW;
import static jtermios.JTermios.VMIN;
import static jtermios.JTermios.VTIME;
import static jtermios.JTermios.*;


public class JTermIOsSerial extends SerialPort {

    private static final Logger logger = getLogger(JTermIOsSerial.class.getName());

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
    private static final int STATUS_RI = 0x10;
    private static final int STATUS_CD = 0x20;
    private static final int STATUS_DATA_AVAIL = 1;
    private static final int STATUS_OUTPUTEMPTY = 2;
    private int notificationMask = 0;
    private static final int NOTIFY_DataAvailable = 1;
    private static final int NOTIFY_OutputEmpty = 2;
    private static final int NOTIFY_CTS = 4;
    private static final int NOTIFY_DSR = 8;
    private static final int NOTIFY_RingIndicator = 0x10;
    private static final int NOTIFY_CarrierDetect = 0x20;
    private static final int NOTIFY_OverrunError = 0x40;
    private static final int NOTIFY_ParityError = 0x80;
    private static final int NOTIFY_FramingError = 0x100;
    private static final int NOTIFY_BreakInterrupt = 0x200;

    public JTermIOsSerial(String theName) throws IOException {
        this.name = theName;
        if (this.port_fd == 0) {
            String portName = Portmapping.translatePortname(theName);
            if (System.getProperty("debug_portmap") != null) {
                System.err.println("MacosSerial(" + theName + ") = " + portName);
            }

            try {
                this.port_fd = nativeOpenPort(portName);
            } catch (IOException e) {
                throw new IOException("  Error opening \"" + portName + "\"\n  " + e.getMessage());
            }

            try {
                JTermIOsSerial.nativeSetSerialPortParams(this.port_fd, this.baud, this.databits, this.stopbits, this.parity, this.flowcontrol);
            } catch (Exception ignored) {
            }

            this.readerThread = new SSReaderThread();
            this.readerThread.start();
        }
    }

    private static int nativeOpenPort(String name) throws IOException {
        // Try to open the serial port with read/write access
        int portHandle = open(name, O_RDWR | O_NOCTTY | O_NONBLOCK | O_CLOEXEC);
        if (portHandle <= 0) {
            throw new IOException("Failed to open port " + name + ", errno: " + errno());
        }

        // The exclusive lock part (flock) is not directly available in jtermios and is platform-specific.
        // It might need a custom JNA mapping if it's a hard requirement.
        // For now, I'm skipping the flock logic.

        // autoFlushIOBuffers logic
        try {
            sleep(10); // Corresponds to sleep(0, 10000000)
        } catch (InterruptedException ignored) {}
        nativeFlush(portHandle);

        return portHandle;
    }

    @Override
    public int getBaudRate() {
        if (this.port_fd != 0) {
            return nativeGetBaudRate(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static int nativeGetBaudRate(int fd) {
        Termios termios = new Termios();
        tcgetattr(fd, termios);
        return cfgetispeed(termios);
    }

    @Override
    public int getDataBits() {
        if (this.port_fd != 0) {
            return nativeGetDataBits(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static int nativeGetDataBits(int fd) {
        Termios termios = new Termios();
        if (tcgetattr(fd, termios) < 0) {
            return -1;
        }
        int c_cflag = termios.c_cflag;
        return switch (c_cflag & CSIZE) {
            case CS5 -> 5;
            case CS6 -> 6;
            case CS7 -> 7;
            case CS8 -> 8;
            default -> -1;
        };
    }

    @Override
    public int getStopBits() {
        if (this.port_fd != 0) {
            return nativeGetStopBits(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static int nativeGetStopBits(int fd) {
        Termios termios = new Termios();
        if (tcgetattr(fd, termios) < 0) {
            return -1;
        }
        int c_cflag = termios.c_cflag;
        return (c_cflag & CSTOPB) != 0 ? STATUS_OUTPUTEMPTY : STATUS_DATA_AVAIL;
    }

    @Override
    public int getParity() {
        if (this.port_fd != 0) {
            return nativeGetParity(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static int nativeGetParity(int fd) {
        Termios termios = new Termios();
        if (tcgetattr(fd, termios) < 0) {
            return -1;
        }
        int c_cflag = termios.c_cflag;
        if ((c_cflag & PARENB) == 0)
            return PARITY_NONE;
        if ((c_cflag & PARODD) != 0)
            return PARITY_ODD;
        return PARITY_EVEN;
    }

    @Override
    public void sendBreak(int millis) {
        if (this.port_fd != 0) {
            nativeSendBreak(this.port_fd, millis);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static void nativeSendBreak(int fd, int millis) {
        tcsendbreak(fd, millis);
    }

    @Override
    public int getFlowControlMode() {
        if (this.port_fd != 0) {
            return this.nativeGetFlowControlMode(this.port_fd);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private int nativeGetFlowControlMode(int fd) {
        // This is a simplified check. Real implementation might be more complex.
        // Returning the currently stored flowcontrol mode.
        return this.flowcontrol;
    }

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
            return (nativeGetStatusFlags(this.port_fd) & STATUS_CD) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isCTS() {
        if (this.port_fd != 0) {
            return (nativeGetStatusFlags(this.port_fd) & STATUS_CTS) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isDSR() {
        if (this.port_fd != 0) {
            return (nativeGetStatusFlags(this.port_fd) & STATUS_DSR) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isDTR() {
        if (this.port_fd != 0) {
            return (nativeGetStatusFlags(this.port_fd) & STATUS_DTR) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isRI() {
        if (this.port_fd != 0) {
            return (nativeGetStatusFlags(this.port_fd) & STATUS_RI) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isRTS() {
        if (this.port_fd != 0) {
            return (nativeGetStatusFlags(this.port_fd) & STATUS_RTS) > 0;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static int nativeGetStatusFlags(int fd) {
        int[] status = {0};
        ioctl(fd, TIOCMGET, status);
        return status[0];
    }

    @Override
    public void setDTR(boolean dtr) {
        if (this.port_fd != 0) {
            nativeSetDTR(this.port_fd, dtr);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static void nativeSetDTR(int fd, boolean dtr) {
        int[] status = {0};
        ioctl(fd, TIOCMGET, status);
        ioctl(fd, TIOCMSET, dtr ? (status[0] | TIOCM_DTR) : (status[0] & ~TIOCM_DTR));
    }

    @Override
    public void setRTS(boolean rts) {
        if (this.port_fd != 0) {
            nativeSetRTS(this.port_fd, rts);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    private static void nativeSetRTS(int fd, boolean rts) {
        int[] status = {0};
        ioctl(fd, TIOCMGET, status);
        ioctl(fd, TIOCMSET, rts ? (status[0] | TIOCM_RTS) : (status[0] & ~TIOCM_RTS));
    }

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

    private void nativeSetFramingByte(int fd, int framingByte) {
        // jtermios does not have a direct equivalent for setting a framing byte.
    }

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
                nativeSetSerialPortParams(this.port_fd, baudrate, dataBits, stopBits, parity, this.flowcontrol);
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

    private static void nativeSetSerialPortParams(int fd, int baudrate, int dataBits, int stopBits, int parity, int flowControl) {
        Termios termios = new Termios();
        if (tcgetattr(fd, termios) < 0) {
            return;
        }

        // Set baud rate
        int speed = B9600; // default
        if (baudrate == 115200) speed = B115200; // Add other speeds as needed
        cfsetispeed(termios, speed);
        cfsetospeed(termios, speed);

        termios.c_cflag &= ~CSIZE;
        switch (dataBits) {
            case 5: termios.c_cflag |= CS5; break;
            case 6: termios.c_cflag |= CS6; break;
            case 7: termios.c_cflag |= CS7; break;
            case 8:
            default: termios.c_cflag |= CS8; break;
        }

        if (stopBits == 2) {
            termios.c_cflag |= CSTOPB;
        } else {
            termios.c_cflag &= ~CSTOPB;
        }

        termios.c_cflag &= ~(PARENB | PARODD);
        if (parity == PARITY_EVEN) {
            termios.c_cflag |= PARENB;
        } else if (parity == PARITY_ODD) {
            termios.c_cflag |= (PARENB | PARODD);
        }

        termios.c_cflag |= (CLOCAL | CREAD);

        // Flow control
        termios.c_iflag &= ~(IXON | IXOFF | IXANY);
        if ((flowControl & FLOWCONTROL_RTSCTS_IN) != 0 || (flowControl & FLOWCONTROL_RTSCTS_OUT) != 0) {
            termios.c_cflag |= CRTSCTS;
        }

        tcsetattr(fd, TCSANOW, termios);
    }

    @Override
    public void setFlowControlMode(int flowControl) throws UnsupportedCommOperationException {
        if (this.port_fd != 0) {
            if ((flowControl & 3) != 0 && (flowControl & 12) != 0) {
                throw new UnsupportedCommOperationException("Cannot mix hardware and software flow control");
            } else {
                try {
                    nativeSetSerialPortParams(this.port_fd, this.baud, this.databits, this.stopbits, this.parity, flowControl);
                    this.flowcontrol = flowControl;
                } catch (Exception e) {
                    logger.log(Level.ERROR, e.getMessage(), e);
                }
            }
        } else {
            throw new UnsupportedCommOperationException("This port has not been opened yet");
        }
    }

    @Override
    public void notifyOnBreakInterrupt(boolean enable) {
        this.notificationMask &= 0xffff_fdff;
        if (enable) {
            this.notificationMask |= NOTIFY_BreakInterrupt;
        }
    }

    @Override
    public void notifyOnCarrierDetect(boolean enable) {
        this.notificationMask &= 0xffff_ffdf;
        if (enable) {
            this.notificationMask |= NOTIFY_CarrierDetect;
        }
    }

    @Override
    public void notifyOnCTS(boolean enable) {
        this.notificationMask &= 0xffff_fffb;
        if (enable) {
            this.notificationMask |= NOTIFY_CTS;
        }
    }

    @Override
    public void notifyOnDataAvailable(boolean enable) {
        this.notificationMask &= 0xffff_fffe;
        if (enable) {
            this.notificationMask |= NOTIFY_DataAvailable;
        }
    }

    @Override
    public void notifyOnDSR(boolean enable) {
        this.notificationMask &= 0xffff_fff7;
        if (enable) {
            this.notificationMask |= NOTIFY_DSR;
        }
    }

    @Override
    public void notifyOnFramingError(boolean enable) {
        this.notificationMask &= 0xffff_feff;
        if (enable) {
            this.notificationMask |= NOTIFY_FramingError;
        }
    }

    @Override
    public void notifyOnOutputEmpty(boolean enable) {
        this.notificationMask &= 0xffff_fffd;
        if (enable) {
            this.notificationMask |= NOTIFY_OutputEmpty;
        }
    }

    @Override
    public void notifyOnOverrunError(boolean enable) {
        this.notificationMask &= 0xffff_ffbf;
        if (enable) {
            this.notificationMask |= NOTIFY_OverrunError;
        }
    }

    @Override
    public void notifyOnParityError(boolean enable) {
        this.notificationMask &= 0xffff_ff7f;
        if (enable) {
            this.notificationMask |= NOTIFY_ParityError;
        }
    }

    @Override
    public void notifyOnRingIndicator(boolean enable) {
        this.notificationMask &= 0xffff_ffef;
        if (enable) {
            this.notificationMask |= NOTIFY_RingIndicator;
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
            } catch (Exception e) {
                logger.log(Level.ERROR, e.getMessage(), e);
            } finally {
                super.close();
            }
        }
    }

    private void nativeClosePort(int fd) {
        // Force the port to enter non-blocking mode to ensure that any current reads return
        Termios options = new Termios();
        tcgetattr(fd, options);
        options.c_cc[VMIN] = 0;
        options.c_cc[VTIME] = 0;
        fcntl(fd, F_SETFL, O_NONBLOCK);
        if (tcsetattr(fd, TCSANOW, options) < 0) {
            logger.log(Level.WARNING, "nativeClosePort: tcsetattr failed, errno: " + errno());
        }

        // Unblock, unlock, and close the port
        // fdatasync is not in JTermios, tcdrain is similar for serial ports
        tcdrain(fd);
        if (tcflush(fd, TCIOFLUSH) < 0) {
            logger.log(Level.WARNING, "nativeClosePort: tcflush failed, errno: " + errno());
        }
        // flock is not in JTermios
        int ret;
        do {
            ret = JTermios.close(fd);
        } while (ret < 0 && errno() == EINTR);

        synchronized (write_finished_flag_lock) {
            this.port_fd = -1;
        }
    }

    private static int nativeAvailable(int fd) {
        int[] count = {0};
        if (ioctl(fd, FIONREAD, count) < 0) {
            return 0;
        }
        return count[0];
    }

    private static int nativeRead(int fd, byte[] buffer, int offset, int len, int timeout, int threshold) {
        // The read implementation in jtermios doesn't use offset. We need to handle it.
        // For simplicity, this implementation will ignore offset and read into a temporary buffer.
        // A more robust solution would handle the offset correctly.
        byte[] tempBuf = new byte[len];
        int bytesRead = read(fd, tempBuf, len);
        if (bytesRead > 0) {
            System.arraycopy(tempBuf, 0, buffer, offset, bytesRead);
        }
        return bytesRead;
    }

    private static int nativeWrite(int fd, byte[] buffer, int offset, int len) {
        // jtermios write also does not support offset.
        if (offset == 0) {
            return write(fd, buffer, len);
        }
        byte[] tempBuf = new byte[len];
        System.arraycopy(buffer, offset, tempBuf, 0, len);
        return write(fd, tempBuf, len);
    }

    private static int nativeFlush(int fd) {
        return tcdrain(fd);
    }

    private static void nativeWaitForEvent(int fd) {
        // This can be implemented with select() or poll()
        Pollfd[] fds = new Pollfd[]{new Pollfd()};
        fds[0].fd = fd;
        fds[0].events = POLLIN;
        int ret = poll(fds, 1, -1); // Wait indefinitely
//logger.log(Level.TRACE, "poll: " + ret);
    }

    private static int nativeCheckBreak(int fd) {
        // jtermios does not provide a direct way to check for break interrupts after they occurred.
        // This is often handled by reading the input stream for a NUL byte with framing error.
        return 0;
    }

    private static int nativeCheckParityErrors(int fd) {
        // Similar to break, this is often detected during read operations.
        return 0;
    }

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

    private static int nativeReaderThread(int fd) {
        Pollfd[] fds = new Pollfd[]{new Pollfd()};
        fds[0].fd = fd;
        fds[0].events = POLLIN;

        while (true) {
            int ret = poll(fds, 1, -1); // Wait indefinitely
//logger.log(Level.TRACE, "poll: " + ret);
            if (ret < 0) {
                if (errno() == EINTR) {
                    continue;
                }
                return -1; // Error
            }
        }
    }

    private class SSReaderThread extends Thread {

        @Override
        public void run() {
            if (nativeReaderThread(port_fd) < 0) {
                synchronized (JTermIOsSerial.this) {
                    portInError = true;
                }
            }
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

        @Override
        public void run() {
            this.lastCD = isCD();
            this.lastRI = isRI();
            this.lastDSR = isDSR();
            this.lastCTS = isCTS();

            while (port_fd != 0) {
                nativeWaitForEvent(port_fd);
                if (port_fd == 0) {
                    break;
                }

                if (nativeAvailable(port_fd) > 0) {
                    this.RaiseEvent(notificationMask, NOTIFY_DataAvailable, 1, false, true);
                }

                if (port_fd == 0) {
                    break;
                }

                synchronized (write_finished_flag_lock) {
                    if (write_finished_flag) {
                        write_finished_flag = false;
                        this.RaiseEvent(notificationMask, NOTIFY_OutputEmpty, 2, false, true);
                    }
                }

                if (port_fd == 0) {
                    break;
                }

                int nbrks;
                if ((nbrks = nativeCheckBreak(port_fd)) > 0) {
                    while (nbrks-- > 0) {
                        this.RaiseEvent(notificationMask, NOTIFY_BreakInterrupt, 10, false, true);
                        if (port_fd == 0) {
                            break;
                        }
                    }
                }

                int npar = nativeCheckParityErrors(port_fd);
                if (npar > 0) {
                    while (npar-- > 0) {
                        this.RaiseEvent(notificationMask, NOTIFY_ParityError, 8, false, true);
                        if (port_fd == 0) {
                            break;
                        }
                    }
                }

                int statusFlag = nativeGetStatusFlags(port_fd);
                boolean newCD = (statusFlag & STATUS_CD) > 0;
                boolean newDSR = (statusFlag & STATUS_DSR) > 0;
                boolean newCTS = (statusFlag & STATUS_CTS) > 0;
                boolean newRI = (statusFlag & STATUS_RI) > 0;
                if (newCD != this.lastCD) {
                    this.RaiseEvent(notificationMask, NOTIFY_CarrierDetect, 6, this.lastCD, newCD);
                    this.lastCD = newCD;
                }

                if (port_fd == 0) {
                    break;
                }

                if (newDSR != this.lastDSR) {
                    this.RaiseEvent(notificationMask, NOTIFY_DSR, 4, this.lastDSR, newDSR);
                    this.lastDSR = newDSR;
                }

                if (port_fd == 0) {
                    break;
                }

                if (newCTS != this.lastCTS) {
                    this.RaiseEvent(notificationMask, NOTIFY_CTS, 3, this.lastCTS, newCTS);
                    this.lastCTS = newCTS;
                }

                if (port_fd == 0) {
                    break;
                }

                if (newRI != this.lastRI) {
                    this.RaiseEvent(notificationMask, NOTIFY_RingIndicator, 5, this.lastRI, newRI);
                    this.lastRI = newRI;
                }

                if (port_fd == 0) {
                    break;
                }
            }

        }

        private void RaiseEvent(int notificationMask, int event_notify_bit, int event, boolean lastValue, boolean newValue) {
            if (listener != null && lastValue != newValue && (notificationMask & event_notify_bit) != 0) {
                listener.serialEvent(new SerialPortEvent(JTermIOsSerial.this, event, lastValue, newValue));
            }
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
            if (port_fd != 0) {
                if (b != null) {
                    if (len + offset > b.length) {
                        write_up_to = b.length - offset;
                    }

                    nativeWrite(port_fd, b, offset, write_up_to);
                    synchronized (write_finished_flag_lock) {
                        write_finished_flag = true;
                    }
                }

            } else {
                throw new IOException("This port has not been opened yet");
            }
        }

        @Override
        public void flush() throws IOException {
            if (port_fd != 0) {
                int statusx = nativeFlush(port_fd);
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
            if (portInError) {
                return Integer.MAX_VALUE;
            } else if (port_fd != 0) {
                return nativeAvailable(port_fd);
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

                if (port_fd != 0) {
                    int status = nativeRead(port_fd, b, offset, read_up_to, rcvTimeout, rcvThreshold);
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
                if (portInError) {
                    this.close();
                    throw new IOException("Port closed due to error");
                }
            }

            if (port_fd != 0) {
                int ret = nativeRead(port_fd, tmpbuf, 0, 1, rcvTimeout, rcvThreshold);
                return ret == 1 ? tmpbuf[0] & 255 : -1;
            } else {
                throw new IOException("This port has not been opened yet");
            }
        }
    }
}
