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

import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Enumeration;
import java.util.StringTokenizer;
import javax.comm.CommDriver;
import javax.comm.CommPort;
import javax.comm.CommPortIdentifier;
import javax.comm.UnsupportedCommOperationException;

import static java.lang.System.getLogger;
import static javax.comm.CommPortIdentifier.PORT_PARALLEL;
import static javax.comm.CommPortIdentifier.PORT_SERIAL;


public class JTermIOsDriver implements CommDriver {

    private static final Logger logger = getLogger(JTermIOsDriver.class.getName());

    @Override
    public void initialize() {
        String driverName = null;

        String portmapFilename = null;
        String propFilename;

        portmapFilename = findConfFile("portmap.conf");
        propFilename = CommProperties.getPropFilename();
        if (System.getProperty("props") != null) {
            logger.log(Level.DEBUG, "implementation version = 3.0");
            logger.log(Level.DEBUG, "javax.comm.properties  = " + propFilename);
            logger.log(Level.DEBUG, "portmap.conf           = " + portmapFilename);
            logger.log(Level.DEBUG, "Driver class name      = " + driverName);
        }
        try {
            try {
                logger.log(Level.DEBUG, "driver: " + this);
                Portmapping.refreshPortDatabase(portmapFilename, this, new PlatformPortBundle());
            } catch (Exception e) {
                logger.log(Level.ERROR, e.getMessage(), e);
            }
        } catch (Exception e) {
            logger.log(Level.ERROR, e.getMessage(), e);
        }
    }

    @Override
    public CommPort getCommPort(String portName, int portType) {
        CommPort port = null;

        try {
            switch (portType) {
                case PORT_SERIAL:
                    port = new JTermIOsSerial(portName);
                    break;
                case PORT_PARALLEL:
                    port = new JTermIOsParallel(portName);
            }

            return port;
        } catch (IOException e) {
            System.err.println("\n");
            throw new RuntimeException("\n" + e.getMessage());
        }
    }

    @Override
    public CommPort getCommPort(FileDescriptor fd) throws UnsupportedCommOperationException {
        throw new UnsupportedCommOperationException();
    }

    @Override
    public Enumeration<CommPortIdentifier> getPortIdentifiers() {
        return Portmapping.getCommPortIdentifiers();
    }

    @Override
    public void addPortName(String portName, int portType) {
        Portmapping.add(new CommPortIdentifier(portName, null, portType, this));
    }

    private static String findConfFile(String filename) {
        if ((new File(filename)).exists()) {
            return filename;
        } else {
            StringTokenizer st = new StringTokenizer(System.getProperty("java.class.path"), File.pathSeparator);
            while (st.hasMoreTokens()) {
                File p = null;
                File f = new File(st.nextToken());
                if (f.exists()) {
                    if (f.isDirectory()) {
                        p = new File(f.getPath() + File.separator + filename);
                    } else if (f.getParent() != null) {
                        p = new File(f.getParent() + File.separator + filename);
                    }
                    if (p != null && p.exists()) {
                        return p.getPath();
                    }
                }
            }
            String defaultPath = System.getProperty("java.home") + File.separator + "lib" + File.separator + filename;
            if ((new File(defaultPath)).exists()) {
                return defaultPath;
            } else {
                defaultPath = System.getProperty("java.home") + File.separator + "jre" + File.separator + "lib" + File.separator + filename;
                if ((new File(defaultPath)).exists()) {
                    return defaultPath;
                } else {
                    return null;
                }
            }
        }
    }
}
