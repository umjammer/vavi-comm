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

package javax.comm;

import java.io.FileDescriptor;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import static java.lang.System.getLogger;
import static javax.comm.CommPortOwnershipListener.PORT_OWNED;
import static javax.comm.CommPortOwnershipListener.PORT_OWNERSHIP_REQUESTED;
import static javax.comm.CommPortOwnershipListener.PORT_UNOWNED;


/**
 * Communications port management. {@code CommPortIdentifier}
 * is the central class for controlling access to communications ports.
 * It includes methods for:
 * <ul>
 * <li>Determining the communications ports made available by the driver.</li>
 * <li>Opening communications ports for I/O operations.</li>
 * <li>Determining port ownership.</li>
 * <li>Resolving port ownership contention.</li>
 * <li>Managing events that indicate changes in port ownership status.</li>
 * </ul>
 * An application first uses methods in {@code CommPortIdentifier}
 * to negotiate with the driver to discover which communication ports
 * are available and then select a port for opening. It then uses
 * methods in other classes like {@code CommPort}, {@code ParallelPort}
 * and {@code SerialPort} to communicate through the port.
 *
 * @author Jagane Sundar, Paul Klissner - Substantially re-written in 3.0
 * @see CommPort
 * @see CommPortOwnershipListener
 * @see ParallelPort
 * @see SerialPort
 */
public class CommPortIdentifier {

    private static final Logger logger = getLogger(CommPortIdentifier.class.getName());

    public static final int PORT_SERIAL = 1;
    public static final int PORT_PARALLEL = 2;

    private final int portType;
    private final CommDriver commDriver;
    private static final Object lock = new Object();
    private CommPort port;
    private List<CommPortOwnershipListener> listeners;
    String name;
    String owner;
    boolean owned;
    boolean waitingForPortAvailability;

    /**
     * Constructor
     *
     * @param name   Name to give this port
     * @param port   Instantiation of CommPort implementation
     * @param type   PORT_SERIAL or PORT_PARALLEL
     * @param driver Driver associated with this port.
     */
    public CommPortIdentifier(String name, CommPort port, int type, CommDriver driver) {
        this.name = name;
        this.port = port;
        this.portType = type;
        commDriver = driver;
        this.owner = null;
        this.owned = false;
    }

    /**
     * Obtains an enumeration object that contains a CommPortIdentifier
     * object for each port in the system.
     *
     * @return Enumeration that can be used to
     * enumerate all the ports known to the system
     */
    public static Enumeration<CommPortIdentifier> getPortIdentifiers() {
        return CommDriver.factory().getPortIdentifiers();
    }

    /**
     * Obtains a {@code CommPortIdentifier} object by using a port name.
     * The port name may have been stored in persistent storage by the application.
     *
     * @param portName name of the port to open
     * @return CommPortIdentifier object
     * @throws javax.comm.NoSuchPortException if the port does not exist
     */
    public static CommPortIdentifier getPortIdentifier(String portName) throws NoSuchPortException {
        synchronized (lock) {
            Enumeration<CommPortIdentifier> e = CommDriver.factory().getPortIdentifiers();
            CommPortIdentifier cpi;
            do {
                if (!e.hasMoreElements()) {
                    throw new NoSuchPortException(portName);
                }
                cpi = e.nextElement();
logger.log(Level.DEBUG, "cpi: " + cpi.name);
            } while (!cpi.name.equals(portName));
            return cpi;
        }
    }

    /**
     * Obtains the {@code CommPortIdentifier} object corresponding
     * to a port that has already been opened by the application.
     *
     * @param port a CommPort object obtained from a previous open
     * @return CommPortIdentifier object
     * @throws javax.comm.NoSuchPortException if the port object is invalid
     */
    public static CommPortIdentifier getPortIdentifier(CommPort port) throws NoSuchPortException {
        synchronized (lock) {
            Enumeration<CommPortIdentifier> e = CommDriver.factory().getPortIdentifiers();
            CommPortIdentifier cpi;
            do {
                if (!e.hasMoreElements()) {
                    throw new NoSuchPortException(port.name);
                }
                cpi = e.nextElement();
            } while (cpi.port != port);
            return cpi;
        }
    }

    /**
     * Adds {@code portName} to the list of ports.
     *
     * @param portName The name of the port being added
     * @param portType The type of the port being added
     * @param driver   The driver representing the port being added
     * @see javax.comm.CommDriver
     * @since CommAPI 1.1
     */
    public static void addPortName(String portName, int portType, CommDriver driver) {
        driver.addPortName(portName, portType);
    }

    /**
     * Adds {@code portName} to the list of ports.
     * Used for adding a user-created pseudo-terminal (pty) for testing purposes.
     *
     * @param portName The name of the port being added
     * @param portType The type of the port being added
     * @see javax.comm.CommDriver
     * @since CommAPI 4.0
     */
    public static void addPortName(String portName, int portType) {
        addPortName(portName, portType, CommDriver.factory());
    }

    /**
     * Opens the communications port. {@code open} obtains
     * exclusive ownership of the port. If the port is owned by some
     * other application, a {@code PORT_OWNERSHIP_REQUESTED} event
     * is propagated using the {@code CommPortOwnershipListener}
     * event mechanism. If the application that owns the port calls
     * {@code close} during the event processing, then this
     * {@code open} will succeed.
     * There is one {@code InputStream} and one {@code OutputStream}
     * associated with each port. After a port is opened with
     * {@code open}, then all calls to {@code getInputStream}
     * will return the same stream object until {@code close}
     * is called.
     *
     * @param appname Name of application making this call. This name
     *                will become the owner of the port.  Useful when
     *                resolving ownership contention.
     * @param timeout Time in milliseconds to block waiting for port open.
     * @return CommPort object
     * @throws javax.comm.PortInUseException if the port is in use by some other
     *                                       application that is not willing to relinquish ownership
     */
    public synchronized CommPort open(String appname, int timeout) throws PortInUseException {
        try {
            if (this.owned) {
                this.waitingForPortAvailability = true;
                this.fireOwnershipEvent(PORT_OWNERSHIP_REQUESTED);
                this.wait(timeout);
                this.waitingForPortAvailability = false;
                if (this.owned) {
                    throw new PortInUseException(this.getCurrentOwner());
                }
            }
        } catch (InterruptedException e) {
            this.waitingForPortAvailability = false;
            return null;
        }
        this.port = commDriver.getCommPort(this.name, this.portType);
        if (this.port == null) {
            throw new PortInUseException("another application");
        } else {
            this.fireOwnershipEvent(PORT_OWNED);
            this.owned = true;
            this.owner = appname;
            return this.port;
        }
    }

    /**
     * Opens the communications port using a {@code FileDescriptor}
     * object on platforms that support this technique.
     *
     * @param fd The {@code FileDescriptor} associated with this CommPort.
     * @return CommPort object.
     * @throws javax.comm.UnsupportedCommOperationException on platforms
     *                                                      which do not support this functionality.
     */
    public CommPort open(FileDescriptor fd) throws UnsupportedCommOperationException, PortInUseException {
        return commDriver.getCommPort(fd); // TODO make this similar to above
    }

    /**
     * Returns the name of the port.
     *
     * @return the name of the port
     */
    public String getName() {
        return this.name;
    }

    /**
     * Returns the port type.
     *
     * @return portType - PORT_SERIAL or PORT_PARALLEL
     */
    public int getPortType() {
        return this.portType;
    }

    /**
     * Returns the owner of the port.
     *
     * @return current owner of the port.
     */
    public String getCurrentOwner() {
        return this.owned ? this.owner : "Port currently unowned";
    }

    /**
     * Checks whether the port is owned.
     *
     * @return boolean    true  if port is owned by an application,
     * false if port is not owned.
     */
    public boolean isCurrentlyOwned() {
        return this.owned;
    }

    synchronized void internalClosePort() {
        this.owned = false;
        this.owner = null;
        this.port = null;
        this.notifyAll();
        if (!this.waitingForPortAvailability) {
            this.fireOwnershipEvent(PORT_UNOWNED);
        }
    }

    /**
     * Registers an interested application so that it can receive notification
     * of changes in port ownership. This includes notification of the following events:
     * <ul>
     * <li>{@code PORT_OWNED}:   Port became owned</li>
     * <li>{@code PORT_UNOWNED}: Port became unowned</li>
     * <li>{@code PORT_OWNERSHIP_REQUESTED} If the application owns this port and is willing to give up ownership,
     * then it should call {@code close} now.</li>
     * </ul>
     * The {@code ownershipChange} method of the listener registered
     * using {@code addPortOwnershipListener} will be called with one
     * of the above events.
     *
     * @param listener CommPortOwnershipListener callback object
     */
    public void addPortOwnershipListener(CommPortOwnershipListener listener) {
        if (this.listeners == null) {
            this.listeners = new Vector<>();
        }
        if (!this.listeners.contains(listener)) {
            this.listeners.add(listener);
        }
    }

    /**
     * Deregisters a {@code CommPortOwnershipListener} registered using
     * {@code addPortOwnershipListener}
     *
     * @param listener The CommPortOwnershipListener object that was
     *                 previously registered using addPortOwnershipListener
     */
    public void removePortOwnershipListener(CommPortOwnershipListener listener) {
        if (this.listeners != null) {
            this.listeners.remove(listener);
        }
    }

    @SuppressWarnings("WhileLoopReplaceableByForEach")
    void fireOwnershipEvent(int type) {
        if (this.listeners != null) {
            Iterator<?> e = this.listeners.iterator();
            while (e.hasNext()) {
                ((CommPortOwnershipListener) e.next()).ownershipChange(type);
            }
        }
    }
}
