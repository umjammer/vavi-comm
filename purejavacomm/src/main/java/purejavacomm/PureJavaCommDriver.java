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

package purejavacomm;

import java.io.FileDescriptor;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import javax.comm.CommDriver;
import javax.comm.CommPort;
import javax.comm.CommPortIdentifier;
import javax.comm.PortInUseException;

import jtermios.Termios;

import static java.lang.System.getLogger;
import static javax.comm.CommPortIdentifier.PORT_SERIAL;
import static jtermios.JTermios.ENOENT;
import static jtermios.JTermios.ENOTTY;
import static jtermios.JTermios.O_NOCTTY;
import static jtermios.JTermios.O_NONBLOCK;
import static jtermios.JTermios.O_RDWR;
import static jtermios.JTermios.errno;
import static jtermios.JTermios.getPortList;
import static jtermios.JTermios.tcgetattr;


public class PureJavaCommDriver implements CommDriver {

    private static final Logger logger = getLogger(PureJavaCommDriver.class.getName());

    private static final Object m_Mutex = new Object();
    private static final Hashtable<String, CommPortIdentifier> m_PortIdentifiers = new Hashtable<>();

    @Override
    public void initialize() {
    }

    @Override
    public CommPort getCommPort(String name, int portType) throws PortInUseException {
        int timeout = 0; // TODO system property?
        CommPort port = new PureJavaSerialPort(name, timeout); // FIXME timeout here is not used

        // check if we can open a port with the given name
        int fd = jtermios.JTermios.open(name, O_RDWR | O_NOCTTY | O_NONBLOCK);
        if (fd != -1) {
logger.log(Level.DEBUG, "fd: " + fd);
            // yep, it exists, now check to see if it's really a serial
            // port
            if (tcgetattr(fd, new Termios()) != -1 || errno() != ENOTTY) {
                jtermios.JTermios.close(fd);
                m_PortIdentifiers.put(name, new CommPortIdentifier(name, port, PORT_SERIAL, this));
            } else {
                // Not a serial port, or we can't access it
                jtermios.JTermios.close(fd);
logger.log(Level.DEBUG, "close");
            }
        } else if (errno() != ENOENT) {
            // exists but couldn't open. cannot throw anything here, so
            // return a port for it. Might not be a TTY after all, but
            // no way to check that without opening it
            m_PortIdentifiers.put(name, new CommPortIdentifier(name, port, PORT_SERIAL, null));
logger.log(Level.DEBUG, "???");
        }

        return port;
    }

    /* TODO attach port above */
    static void close(CommPort port) {
        synchronized (m_Mutex) {
//            CommPortIdentifier portid = m_OpenPorts.remove(port);
//            if (portid != null) {
//                portid.fireOwnershipEvent(CommPortOwnershipListener.PORT_UNOWNED);
//                m_Owners.remove(portid);
//            }
        }
    }

    @Override
    public CommPort getCommPort(FileDescriptor fd) throws PortInUseException {
        CommPort port = getCommPort(fd.toString(), PORT_SERIAL);
        CommPortIdentifier cdi = new CommPortIdentifier(fd.toString(), port, PORT_SERIAL, this);
        m_PortIdentifiers.put(fd.toString(), cdi);
        return port;
    }

    @Override
    public Enumeration<CommPortIdentifier> getPortIdentifiers() {
        synchronized (m_Mutex) {

            return new Enumeration<>() {
                final List<CommPortIdentifier> m_PortIDs;

                { // insert the  'addPortName' ports to the dynamic port list
                    m_PortIDs = new LinkedList<>();
                    m_PortIDs.addAll(m_PortIdentifiers.values());
                    // and now add the PureSerialPorts
                    List<String> pureports = getPortList();
                    if (pureports != null)
                        for (String name : pureports)
                            m_PortIDs.add(new CommPortIdentifier(name, null, PORT_SERIAL, PureJavaCommDriver.this));
                }

                final Iterator<CommPortIdentifier> m_Iterator = m_PortIDs.iterator();

                @Override
                public boolean hasMoreElements() {
                    return m_Iterator != null ? m_Iterator.hasNext() : false;
                }

                @Override
                public CommPortIdentifier nextElement() {
                    return m_Iterator.next();
                }
            };
        }
    }

    @Override
    public void addPortName(String portName, int portType) {
        synchronized (m_Mutex) {
            m_PortIdentifiers.put(portName, new CommPortIdentifier(portName, null, portType, this));
        }
    }
}
