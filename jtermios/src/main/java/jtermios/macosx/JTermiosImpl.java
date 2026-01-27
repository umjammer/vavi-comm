/*
 * Copyright (c) 2011, Kustaa Nyholm / SpareTimeLabs
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or other
 * materials provided with the distribution.
 *
 * Neither the name of the Kustaa Nyholm or SpareTimeLabs nor the names of its
 * contributors may be used to endorse or promote products derived from this software
 * without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA,
 * OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY
 * OF SUCH DAMAGE.
 */

package jtermios.macosx;

import java.io.File;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Pattern;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.NativeLong;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;

import jtermios.JTermios;
import jtermios.Pollfd;
import jtermios.Termios;
import jtermios.TimeVal;

import static java.lang.System.getLogger;
import static jtermios.JTermios.B9600;
import static jtermios.JTermios.FDSet;
import static jtermios.JTermios.TCSANOW;


public class JTermiosImpl implements jtermios.JTermios.JTermiosInterface {

    private static final Logger logger = getLogger(JTermiosImpl.class.getName());

    private static final int IOSSIOSPEED = 0x8004_5402;
    private static final String DEVICE_DIR_PATH = System.getProperty("purejavacomm.device.dir", "/dev/");
    static final C_lib_DirectMapping m_ClibDM;
    static final C_lib m_Clib;

    static {
        Native.register(C_lib_DirectMapping.class, NativeLibrary.getInstance(Platform.C_LIBRARY_NAME));
        m_ClibDM = new C_lib_DirectMapping();
        m_Clib = m_ClibDM;
    }

    public static class C_lib_DirectMapping implements C_lib {

        @Override
        native public int pipe(int[] fds);

        @Override
        native public int tcdrain(int fd);

        @Override
        native public void cfmakeraw(termios termios);

        @Override
        native public int fcntl(int fd, int cmd, int arg);

        native public int ioctl(int fd, long cmd);

        native public int ioctl(int fd, long cmd, int arg);

        @Override
        native public int ioctl(int fd, NativeLong cmd, int[] arg); // Keep this for interface compat if needed, or change interface

        public int ioctl(int fd, NativeLong cmd, Pointer arg) {
             return ioctl(fd, cmd.longValue(), Pointer.nativeValue(arg));
        }

        native public int ioctl(int fd, long cmd, long arg);

        @Override
        native public int open(String path, int flags);

        @Override
        native public int close(int fd);

        @Override
        native public int tcgetattr(int fd, termios termios);

        @Override
        native public int tcsetattr(int fd, int cmd, termios termios);

        @Override
        native public int cfsetispeed(termios termios, NativeLong i);

        @Override
        native public int cfsetospeed(termios termios, NativeLong i);

        @Override
        native public NativeLong cfgetispeed(termios termios);

        @Override
        native public NativeLong cfgetospeed(termios termios);

        @Override
        native public NativeSize write(int fd, byte[] buffer, NativeSize count);

        @Override
        native public NativeSize read(int fd, byte[] buffer, NativeSize count);

        @Override
        native public int tcflush(int fd, int qs);

        @Override
        native public void perror(String msg);

        @Override
        native public int tcsendbreak(int fd, int duration);

        @Override
        native public int select(int n, fd_set read, fd_set write, fd_set error, timeval timeout);

        public int poll(pollfd.ByReference pfds, int nfds, int timeout) {
            return poll(Pointer.nativeValue(pfds.getPointer()), nfds, timeout);
        }

        native public int poll(long pfds, int nfds, int timeout);
    }

    public interface C_lib extends com.sun.jna.Library {

        int pipe(int[] fds);

        int tcdrain(int fd);

        void cfmakeraw(termios termios);

        int fcntl(int fd, int cmd, int arg);

        int ioctl(int fd, NativeLong cmd, int[] arg);

        int ioctl(int fd, NativeLong cmd, Pointer arg);

        int open(String path, int flags);

        int close(int fd);

        int tcgetattr(int fd, termios termios);

        int tcsetattr(int fd, int cmd, termios termios);

        int cfsetispeed(termios termios, NativeLong i);

        int cfsetospeed(termios termios, NativeLong i);

        NativeLong cfgetispeed(termios termios);

        NativeLong cfgetospeed(termios termios);

        NativeSize write(int fd, byte[] buffer, NativeSize count);

        NativeSize read(int fd, byte[] buffer, NativeSize count);

        int tcflush(int fd, int qs);

        void perror(String msg);

        int tcsendbreak(int fd, int duration);

        int select(int n, fd_set read, fd_set write, fd_set error, timeval timeout);

        int poll(pollfd.ByReference pfds, int nfds, int timeout);
    }

    static public class timeval extends Structure {

        public final NativeLong tv_sec;
        public final NativeLong tv_usec;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList(//
                    "tv_sec",//
                    "tv_usec"//
            );
        }

        public timeval(jtermios.TimeVal timeout) {
            tv_sec = new NativeLong(timeout.tv_sec);
            tv_usec = new NativeLong(timeout.tv_usec);
        }
    }

    static public class pollfd extends Structure {

        public static class ByReference extends pollfd implements Structure.ByReference {

        }

        public int fd;
        public short events;
        public short revents;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList(//
                    "fd",//
                    "events",//
                    "revents"//
            );
        }

        public pollfd() {
        }

        public pollfd(Pollfd pfd) {
            fd = pfd.fd;
            events = pfd.events;
            revents = pfd.revents;
        }
    }

    static public class fd_set extends Structure implements FDSet {

        private final static int NFBBITS = 32;
        private final static int fd_count = 1024;
        public final int[] fd_array = new int[(fd_count + NFBBITS - 1) / NFBBITS];

        @Override
        protected List<String> getFieldOrder() {
            return List.of(//
                    "fd_array"//
            );
        }

        @Override
        public void FD_SET(int fd) {
            fd_array[fd / NFBBITS] |= (1 << (fd % NFBBITS));
        }

        @Override
        public boolean FD_ISSET(int fd) {
            return (fd_array[fd / NFBBITS] & (1 << (fd % NFBBITS))) != 0;
        }

        @Override
        public void FD_ZERO() {
            Arrays.fill(fd_array, 0);
        }

        @Override
        public void FD_CLR(int fd) {
            fd_array[fd / NFBBITS] &= ~(1 << (fd % NFBBITS));
        }
    }

    static public class termios extends Structure {

        public NativeLong c_iflag;
        public NativeLong c_oflag;
        public NativeLong c_cflag;
        public NativeLong c_lflag;
        public final byte[] c_cc = new byte[20];
        public NativeLong c_ispeed;
        public NativeLong c_ospeed;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList(//
                    "c_iflag",//
                    "c_oflag",//
                    "c_cflag",//
                    "c_lflag",//
                    "c_cc",//
                    "c_ispeed",//
                    "c_ospeed"//
            );
        }

        public termios() {
        }

        public termios(jtermios.Termios t) {
            c_iflag.setValue(t.c_iflag);
            c_oflag.setValue(t.c_oflag);
            c_cflag.setValue(t.c_cflag);
            c_lflag.setValue(t.c_lflag);
            System.arraycopy(t.c_cc, 0, c_cc, 0, Math.min(t.c_cc.length, c_cc.length));
            c_ispeed.setValue(t.c_ispeed);
            c_ospeed.setValue(t.c_ospeed);
        }

        public void update(jtermios.Termios t) {
            t.c_iflag = c_iflag.intValue();
            t.c_oflag = c_oflag.intValue();
            t.c_cflag = c_cflag.intValue();
            t.c_lflag = c_lflag.intValue();
            System.arraycopy(c_cc, 0, t.c_cc, 0, Math.min(t.c_cc.length, c_cc.length));
            t.c_ispeed = c_ispeed.intValue();
            t.c_ospeed = c_ospeed.intValue();
        }
    }

    public JTermiosImpl() {
        logger.log(Level.INFO, "instantiating %s".formatted(getClass().getCanonicalName()));
    }

    @Override
    public int errno() {
        return Native.getLastError();
    }

    @Override
    public void cfmakeraw(Termios termios) {
        termios t = new termios(termios);
        m_Clib.cfmakeraw(t);
        t.update(termios);
    }

    @Override
    public int fcntl(int fd, int cmd, int arg) {
        return m_Clib.fcntl(fd, cmd, arg);
    }

    @Override
    public int tcdrain(int fd) {
        return m_Clib.tcdrain(fd);
    }

    @Override
    public int cfgetispeed(Termios termios) {
        return m_Clib.cfgetispeed(new termios(termios)).intValue();
    }

    @Override
    public int cfgetospeed(Termios termios) {
        return m_Clib.cfgetospeed(new termios(termios)).intValue();
    }

    @Override
    public int cfsetispeed(Termios termios, int speed) {
        termios t = new termios(termios);
        int ret = m_Clib.cfsetispeed(t, new NativeLong(speed));
        t.update(termios);
        return ret;
    }

    @Override
    public int cfsetospeed(Termios termios, int speed) {
        termios t = new termios(termios);
        int ret = m_Clib.cfsetospeed(t, new NativeLong(speed));
        t.update(termios);
        return ret;
    }

    @Override
    public int open(String s, int t) {
        if (s != null && !s.startsWith("/")) {
            s = DEVICE_DIR_PATH + s;
        }
        return m_Clib.open(s, t);
    }

    @Override
    public int read(int fd, byte[] buffer, int len) {
        return m_Clib.read(fd, buffer, new NativeSize(len)).intValue();
    }

    @Override
    public int write(int fd, byte[] buffer, int len) {
        return m_Clib.write(fd, buffer, new NativeSize(len)).intValue();
    }

    @Override
    public int close(int fd) {
        return m_Clib.close(fd);
    }

    @Override
    public int tcflush(int fd, int b) {
        return m_Clib.tcflush(fd, b);
    }

    @Override
    public int tcgetattr(int fd, Termios termios) {
        termios t = new termios();
        int ret = m_Clib.tcgetattr(fd, t);
        t.update(termios);
        return ret;
    }

    @Override
    public void perror(String msg) {
        m_Clib.perror(msg);
    }

    @Override
    public int tcsendbreak(int fd, int duration) {
        // If duration is not zero, it sends zero-valued bits for duration*N seconds,
        // where N is at least 0.25, and not more than 0.5.
        return m_Clib.tcsendbreak(fd, duration / 250);
    }

    @Override
    public int tcsetattr(int fd, int cmd, Termios termios) {
        return m_Clib.tcsetattr(fd, cmd, new termios(termios));
    }

    @Override
    public int select(int nfds, FDSet rfds, FDSet wfds, FDSet efds, TimeVal timeout) {
        timeval tout = null;
        if (timeout != null) {
            tout = new timeval(timeout);
        }

        return m_Clib.select(nfds, (fd_set) rfds, (fd_set) wfds, (fd_set) efds, tout);
    }

    @Override
    public int poll(Pollfd[] fds, int nfds, int timeout) {
        if (nfds <= 0 || nfds > fds.length) {
            throw new java.lang.IllegalArgumentException("nfds " + nfds + " must be <= fds.length " + fds.length);
        }
        pollfd.ByReference parampfds = new pollfd.ByReference();
        pollfd[] pfds = (pollfd[]) parampfds.toArray(nfds);
        for (int i = 0; i < nfds; i++) {
            pfds[i].fd = fds[i].fd;
            pfds[i].events = fds[i].events;
        }
        int ret = m_Clib.poll(parampfds, nfds, timeout);
        for (int i = 0; i < nfds; i++) {
            fds[i].revents = pfds[i].revents;
        }
        return ret;
    }

    @Override
    public boolean canPoll() {
        return true;
    }

    @Override
    public FDSet newFDSet() {
        return new fd_set();
    }

    @Override
    public int ioctl(int fd, int cmd, int... data) {
        // At this time, all ioctl commands we have defined are either no parameter or 4 byte parameter.
//logger.log(Level.TRACE, "ioctl: fd: %d, cmd: %x, data: %s".formatted(fd, cmd, data != null ? Arrays.toString(data) : "null"));
        Pointer pdata = null;
        if (data != null && data.length != 0) {
            int len = (cmd >> 16) & 0x1fff;
            if (len == 4) {
                IntByReference ibr = new IntByReference(data[0]);
                pdata = ibr.getPointer();
                int retval = m_Clib.ioctl(fd, new NativeLong(0xffff_ffffL & cmd, true), pdata);
                data[0] = ibr.getValue();
                return retval;
            } else {
                NativeLongByReference libr = new NativeLongByReference(new NativeLong(0xffff_ffffL & data[0], true));
                pdata = libr.getPointer();
                int retval = m_Clib.ioctl(fd, new NativeLong(0xffff_ffffL & cmd, true), pdata);
                data[0] = libr.getValue().intValue();
                return retval;
            }
        }
        return m_Clib.ioctl(fd, new NativeLong(0xffff_ffffL & cmd, true), (Pointer) null);
    }

    @Override
    public List<String> getPortList() {
        File dir = new File(DEVICE_DIR_PATH);
logger.log(Level.TRACE, "DEVICE_DIR_PATH: " + DEVICE_DIR_PATH);
        if (!dir.isDirectory()) {
            logger.log(Level.WARNING, "device directory %s does not exist".formatted(DEVICE_DIR_PATH));
            return null;
        }
        String[] devs = dir.list();
        LinkedList<String> list = new LinkedList<>();
//logger.log(Level.TRACE, "devs: " + (devs != null ? Arrays.asList(devs) : ""));

        Pattern p = JTermios.getPortNamePattern(this);
logger.log(Level.DEBUG, "patetrn: " + p);
        if (devs != null) {
            for (String s : devs) {
                if (p.matcher(s).matches())
                    list.add(s);
            }
        }
logger.log(Level.DEBUG, "list: " + list);
        return list;
    }

    @Override
    public String getPortNamePattern() {
        return "^(tty\\.|cu\\.).*";
    }

    @Override
    public void shutDown() {
    }

    @Override
    public int setspeed(int fd, Termios termios, int speed) {
        int r;
        r = cfsetispeed(termios, speed);
        if (r == 0)
            r = cfsetospeed(termios, speed);
        if (r == 0)
            r = tcsetattr(fd, TCSANOW, termios);
        if (r != 0) {
            // Darell Tan had patched RXTX with this sequence, so lets try this
            if (cfsetispeed(termios, B9600) == 0 && cfsetospeed(termios, B9600) == 0 && tcsetattr(fd, TCSANOW, termios) == 0)
                r = ioctl(fd, IOSSIOSPEED, speed);
        }
        return r;
    }

    @Override
    public int pipe(int[] fds) {
        return m_Clib.pipe(fds);
    }
}