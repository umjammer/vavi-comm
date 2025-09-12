/*
 * Copyright (c) 2025 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.comm.jserialcomm;

import java.io.FileDescriptor;
import java.lang.System.Logger;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import javax.comm.CommDriver;
import javax.comm.CommPort;
import javax.comm.CommPortIdentifier;
import javax.comm.PortInUseException;

import com.fazecast.jSerialComm.SerialPort;

import static java.lang.System.getLogger;
import static javax.comm.CommPortIdentifier.PORT_SERIAL;


/**
 * JSerialCommDriver.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2025-09-09 nsano initial version <br>
 */
public class JSerialCommDriver implements CommDriver {

    private static final Logger logger = getLogger(JSerialCommDriver.class.getName());

    private static final Object m_Mutex = new Object();
    private static final Hashtable<String, CommPortIdentifier> m_PortIdentifiers = new Hashtable<>();

    @Override
    public void initialize() {
    }

    @Override
    public CommPort getCommPort(String name, int portType) throws PortInUseException {
        if (portType == PORT_SERIAL) {
            CommPort port = new JSerialCommSerialPort(name);
            CommPortIdentifier cdi = new CommPortIdentifier(name, port, PORT_SERIAL, this);
            m_PortIdentifiers.put(name, cdi);
            return port;
        } else
            throw new IllegalArgumentException("only serial port is supported.");
    }

    @Override
    public CommPort getCommPort(FileDescriptor fd) throws PortInUseException {
        CommPort port = new JSerialCommSerialPort(fd);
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
                    SerialPort[] pureports = SerialPort.getCommPorts();
                    if (pureports != null)
                        for (SerialPort port : pureports)
                            m_PortIDs.add(new CommPortIdentifier(port.getSystemPortName(), null, PORT_SERIAL, JSerialCommDriver.this));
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
