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
import javax.comm.ParallelPort;
import javax.comm.ParallelPortEvent;
import javax.comm.ParallelPortEventListener;
import javax.comm.UnsupportedCommOperationException;

import jtermios.JTermios;

import static jtermios.JTermios.FIONREAD;
import static jtermios.JTermios.O_RDWR;
import static jtermios.JTermios.ioctl;
import static java.lang.System.getLogger;


class JTermIOsParallel extends ParallelPort {

    private static final Logger logger = getLogger(JTermIOsParallel.class.getName());

    private int port_mode = 1;
    private int port_fd = 0;
    private int rcv_timeout = 0;
    private int rcv_threshold = 0;
    private int framing_byte = -1;
    private int ibuffer_size = 1024;
    private int obuffer_size = 1024;

    public static final int LPT_MODE_ANY = 0;
    public static final int LPT_MODE_SPP = 1;
    public static final int LPT_MODE_PS2 = 2;
    public static final int LPT_MODE_EPP = 3;
    public static final int LPT_MODE_ECP = 4;

    private static final int STATUS_PaperOut = 1;
    private static final int STATUS_PrtBusy = 2;
    private static final int STATUS_PrtSelected = 4;
    private static final int STATUS_PrtTimedOut = 8;
    private static final int STATUS_PrtError = 16;

    private ParallelPortEventListener listener = null;
    private LPInputStream inputStream = null;
    private LPOutputStream outputStream = null;
    private int notificationMask = 0;

    private static final int NOTIFY_ERR = 1;
    private static final int NOTIFY_BUF = 2;

    public JTermIOsParallel(String theName) throws IOException {
        this.name = theName;
        if (this.port_fd == 0) {
            String portName = Portmapping.translatePortname(theName);
            if (System.getProperty("debug_portmap") != null) {
                System.err.println("LinuxParallel(" + theName + ") = " + portName);
            }

            try {
                this.port_fd = nativeOpenPort(portName);
            } catch (IOException e) {
                throw new IOException("  Error opening\"" + portName + "\"\n  " + e.getMessage());
            }
        }
    }

    private static int nativeOpenPort(String port) throws IOException {
        // Use jtermios to open the parallel port device file
        int fd = jtermios.JTermios.open(port, O_RDWR);
        if (fd < 0) {
            throw new IOException("Could not open parallel port: " + port);
        }
        return fd;
    }

    @Override
    public int getOutputBufferFree() {
        return 512;
    }

    @Override
    public int setMode(int mode) throws UnsupportedCommOperationException {
        switch (mode) {
            case 0:
                this.port_mode = LPT_MODE_SPP;
                break;
            case 1:
                this.port_mode = LPT_MODE_SPP;
                break;
            case 2:
                this.port_mode = LPT_MODE_PS2;
                break;
            default:
                throw new UnsupportedCommOperationException("mode not supported");
        }

        return this.port_mode;
    }

    @Override
    public int getMode() {
        return this.port_mode;
    }

    @Override
    public void suspend() {
    }

    @Override
    public void restart() {
    }

    private static boolean nativeGetStatusFlags(int fd, int status) {
        // jtermios does not provide a standard way to get parallel port status.
        // This would require platform-specific ioctl calls (e.g. with PPGETSTATUS on Linux).
        // Returning false as a default.
        return false;
    }

    @Override
    public boolean isPaperOut() {
        if (this.port_fd > 0) {
            return nativeGetStatusFlags(this.port_fd, STATUS_PaperOut);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isPrinterBusy() {
        if (this.port_fd > 0) {
            return nativeGetStatusFlags(this.port_fd, STATUS_PrtBusy);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isPrinterSelected() {
        if (this.port_fd > 0) {
            return nativeGetStatusFlags(this.port_fd, STATUS_PrtSelected);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isPrinterTimedOut() {
        if (this.port_fd > 0) {
            return nativeGetStatusFlags(this.port_fd, STATUS_PrtTimedOut);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isPrinterError() {
        if (this.port_fd > 0) {
            return nativeGetStatusFlags(this.port_fd, STATUS_PrtError);
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public void addEventListener(ParallelPortEventListener lsnr) throws TooManyListenersException {
        if (this.port_fd > 0) {
            if (this.listener != null) {
                throw new TooManyListenersException("only one listner is allowed");
            } else {
                this.listener = lsnr;
            }
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public void removeEventListener() {
        this.listener = null;
    }

    private void raiseEvent(int notify_bit, boolean oldvalue, boolean newvalue) {
        int eventtype = 0;
        if (this.listener != null && (this.notificationMask & notify_bit) > 0) {
            switch (notify_bit) {
                case 1:
                    eventtype = NOTIFY_ERR;
                    break;
                case 2:
                    eventtype = NOTIFY_BUF;
                    break;
                default:
                    return;
            }

            this.listener.parallelEvent(new ParallelPortEvent(this, eventtype, oldvalue, newvalue));
        }
    }

    @Override
    public void notifyOnError(boolean notify) {
        this.notificationMask &= 0xffff_fffe;
        if (notify) {
            this.notificationMask |= NOTIFY_ERR;
        }
    }

    @Override
    public void notifyOnBuffer(boolean notify) {
        this.notificationMask &= 0xffff_fffd;
        if (notify) {
            this.notificationMask |= NOTIFY_BUF;
        }
    }

    @Override
    public InputStream getInputStream() throws IOException {
        if (this.port_fd > 0) {
            if (this.port_mode == LPT_MODE_PS2) {
                if (this.inputStream == null) {
                    this.inputStream = new LPInputStream();
                }

                return this.inputStream;
            } else {
                throw new IOException("This port is not in bidirectional mode");
            }
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        if (this.port_fd > 0) {
            if (this.outputStream == null) {
                this.outputStream = new LPOutputStream();
            }

            return this.outputStream;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public void close() {
        try {
            if (this.port_fd <= 0) {
                throw new IllegalStateException("This port has not been opened yet");
            }

            JTermIOsParallel.nativeClosePort(this.port_fd);
            this.port_fd = 0;
        } catch (IOException e) {
            logger.log(Level.ERROR, e.getMessage(), e);
        }

        super.close();
    }

    private static void nativeClosePort(int fd) throws IOException {
        if (JTermios.close(fd) < 0) {
            throw new IOException("Failed to close port");
        }
    }

    private static int nativeAvailable(int fd) throws IOException {
        int[] count = {0};
        if (ioctl(fd, FIONREAD, count) < 0) {
            return 0;
        }
        return count[0];
    }

    private static byte nativeReadByte(int fd) throws IOException {
        byte[] buf = new byte[1];
        int n = nativeRead(fd, buf, 0, 1);
        if (n == 1) {
            return buf[0];
        }
        return -1;
    }

    private static int nativeRead(int fd, byte[] buf, int ofs, int len) throws IOException {
        // jtermios read does not support offset. We handle it with a temporary buffer.
        byte[] tempBuf = new byte[len];
        int bytesRead = jtermios.JTermios.read(fd, tempBuf, len);
        if (bytesRead > 0) {
            System.arraycopy(tempBuf, 0, buf, ofs, bytesRead);
        }
        return bytesRead;
    }

    public static int nativeWrite(int fd, byte[] buf, int ofs, int len) throws IOException {
        // jtermios write does not support offset. We handle it with a temporary buffer.
        if (ofs == 0) {
            return jtermios.JTermios.write(fd, buf, len);
        }
        byte[] tempBuf = new byte[len];
        System.arraycopy(buf, ofs, tempBuf, 0, len);
        return jtermios.JTermios.write(fd, tempBuf, len);
    }

    @Override
    public void enableReceiveThreshold(int thresh) throws UnsupportedCommOperationException {
        if (this.port_mode == 2) {
            throw new UnsupportedCommOperationException("Receive threshold has not been supported yet");
        } else {
            throw new IllegalStateException("This port is not in bidirectional mode");
        }
    }

    @Override
    public void disableReceiveThreshold() {
        if (this.port_mode == 2) {
            this.rcv_threshold = 0;
        } else {
            throw new IllegalStateException("This port is not in bidirectional mode");
        }
    }

    @Override
    public boolean isReceiveThresholdEnabled() {
        return false;
    }

    @Override
    public int getReceiveThreshold() {
        return this.rcv_threshold;
    }

    @Override
    public void enableReceiveTimeout(int rcvTimeout) {
        if (this.port_mode == LPT_MODE_PS2) {
            this.rcv_timeout = rcvTimeout;
            if (this.port_fd > 0) {
                this.nativeSetTimeout(this.port_fd, this.rcv_timeout * 1000);
            } else {
                throw new IllegalStateException("This port has not been opened yet");
            }
        } else {
            throw new IllegalStateException("The port mode is not bidirectional");
        }
    }

    @Override
    public void disableReceiveTimeout() {
        if (this.port_mode == LPT_MODE_PS2) {
            this.rcv_timeout = 0;
            if (this.port_fd > 0) {
                this.nativeSetTimeout(this.port_fd, this.rcv_timeout);
            } else {
                throw new IllegalStateException("This port has not been opened yet");
            }
        } else {
            throw new IllegalStateException("The port mode is not bidirectional");
        }
    }

    @Override
    public boolean isReceiveTimeoutEnabled() {
        return this.rcv_timeout > 0;
    }

    @Override
    public int getReceiveTimeout() {
        return this.rcv_timeout;
    }

    private void nativeSetTimeout(int fd, int timeout) {
        // Setting read timeouts on parallel ports is not a standard termios feature.
        // This would typically be handled via select/poll timeouts in the read implementation.
        // This is a no-op for now.
    }

    @Override
    public void disableReceiveFraming() {
        if (this.port_mode == LPT_MODE_PS2) {
            this.framing_byte = -1;
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public void enableReceiveFraming(int framingByte) throws UnsupportedCommOperationException {
        if (this.port_mode == LPT_MODE_PS2) {
            this.framing_byte = -1;
            throw new UnsupportedCommOperationException("Receive framing has not been supported yet");
        } else {
            throw new IllegalStateException("This port has not been opened yet");
        }
    }

    @Override
    public boolean isReceiveFramingEnabled() {
        return false;
    }

    @Override
    public int getReceiveFramingByte() {
        return this.framing_byte;
    }

    @Override
    public void setInputBufferSize(int size) {
        this.ibuffer_size = size;
    }

    @Override
    public int getInputBufferSize() {
        return this.ibuffer_size;
    }

    @Override
    public void setOutputBufferSize(int size) {
        this.obuffer_size = size;
    }

    @Override
    public int getOutputBufferSize() {
        return this.obuffer_size;
    }

    class LPOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            byte[] buf = new byte[] {(byte) b};
            if (port_fd > 0) {
                int status = JTermIOsParallel.nativeWrite(port_fd, buf, 0, 1);
                if (status != 1) {
                    throw new IOException("write to parallel port failed");
                }
            } else {
                throw new IllegalStateException("This port is closed");
            }
        }

        @Override
        public void write(byte[] b, int offset, int len) throws IOException {
            int write_up_to = len;
            if (b != null) {
                if (len + offset > b.length) {
                    write_up_to = b.length - offset;
                }

                if (port_fd <= 0) {
                    throw new IllegalStateException("This port has not been closed");
                }

                int status = JTermIOsParallel.nativeWrite(port_fd, b, offset, write_up_to);
                if (status != write_up_to) {
                    throw new IOException("write to parallel port failed");
                }
            }
        }
    }

    class LPInputStream extends InputStream {

        private final byte[] buf = null;

        @Override
        public int available() throws IOException {
            if (port_fd != 0) {
                return JTermIOsParallel.nativeAvailable(port_fd);
            } else {
                throw new IllegalStateException("This port has not been opened yet");
            }
        }

        @Override
        public int read(byte[] b, int offset, int len) throws IOException {
            int read_up_to = len;
            if (b == null) {
                b = new byte[len + offset];
            }

            if (len + offset > b.length) {
                read_up_to = b.length - offset;
            }

            try {
                if (port_fd > 0) {
                    int status = JTermIOsParallel.nativeRead(port_fd, b, offset, read_up_to);
                    return status;
                } else {
                    throw new IllegalStateException("This port has not been opened yet");
                }
            } catch (IOException e) {
                logger.log(Level.ERROR, e.getMessage(), e);
                throw e;
            }
        }

        @Override
        public int read() throws IOException {
            if (port_fd > 0) {
                return nativeReadByte(port_fd) & 0xFF;
            } else {
                throw new IllegalStateException("This port has not been opened yet");
            }
        }
    }
}
