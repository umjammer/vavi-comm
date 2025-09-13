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
import java.util.NoSuchElementException;
import java.util.ServiceLoader;

import static java.lang.System.getLogger;


/**
 * Part of the loadable device driver interface. CommDriver
 * should not be used by application-level programs.
 *
 * @author Jagane Sundar
 */
public interface CommDriver {

    Logger logger = getLogger(CommDriver.class.getName());

    /**
     * initialize() will be called by the CommPortIdentifier's static
     * initializer. The responsibility of this method is:
     * 1) Ensure that the hardware is present.
     * 2) Load any required native libraries.
     * 3) Register the port names with the CommPortIdentifier.
     */
    void initialize();

    /**
     * getCommPort() will be called by CommPortIdentifier.open()
     * portName is a string that was registered earlier using the
     * CommPortIdentifier.addPortName() method.
     * <p>
     * getCommPort() returns an object that extends either SerialPort
     * or ParallelPort.
     */
    CommPort getCommPort(String portName, int portType) throws PortInUseException;

    /**
     *
     * @since 3.0.1
     */
    CommPort getCommPort(FileDescriptor fd) throws UnsupportedCommOperationException, PortInUseException;

    /**
     *
     * @since 3.0.1
     */
    Enumeration<CommPortIdentifier> getPortIdentifiers();

    /**
     * Adds portName to the list of ports.
     *
     * @param portName The name of the port being added
     * @param portType The type of the port being added
     * @since 3.0.1
     */
    void addPortName(String portName, int portType);

    ServiceLoader<CommDriver> drivers = ServiceLoader.load(CommDriver.class);

    /**
     * @return same instance
     * @since 3.0.1
     */
    static CommDriver factory() {
        String specifiedDriver = System.getProperty("javax.comm.CommDriver");
        for (CommDriver driver : drivers) {
            if (specifiedDriver == null) {
logger.log(Level.TRACE, "first driver: " + driver);
                return driver;
            } else if (specifiedDriver.equals(driver.getClass().getName())) {
logger.log(Level.TRACE, "specified driver: " + driver);
                return driver;
            }
        }
        throw new NoSuchElementException("no drivers are registered in META-INF/services/javax.comm.CommDriver: " + specifiedDriver);
    }
}
