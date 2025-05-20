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
import java.util.Enumeration;
import javax.comm.CommDriver;
import javax.comm.CommPort;
import javax.comm.CommPortIdentifier;


public class Portmapping {

    private static CommDriver driver = null;
    private static final int SERIAL = 1;
    private static final int PARALLEL = 2;
    private static final int DEFAULT_ALIASING = 0;
    private static final int DONGLE_ALIASING = 1;

    public static Enumeration refreshPortDatabase(String portMapFilename, CommDriver driver, PathBundle serverPorts) throws IOException {
        Portmapping.driver = driver;
        if (portMapFilename != null) {
            try {
                PortmapDatabase.loadPortmapFile(portMapFilename);
            } catch (IOException var4) {
                System.err.println("Error accessing " + portMapFilename);
            }
        }

        String debug_portmap = System.getProperty("debug_portmap");
        if (debug_portmap != null && debug_portmap.equals("all")) {
            PortmapDatabase.dump();
        }

        registerCommPorts(serverPorts);
        return PortmapDatabase.getCommPortIdentifiers();
    }

    private static void registerCommPorts(PathBundle serverPorts) {
        PathBundle[] portList = serverPorts.getAll();
        Enumeration e;
        int i;
        String termId;
        String fullPath;
        if (SunrayInfo.isSessionActive()) {
            portList = serverPorts.getAll();

            for (i = 0; i < portList.length; ++i) {
                termId = PortmapDatabase.terminalIdToDTUname(SunrayInfo.getSessionTerminalId());
                if (termId != null) {
                    e = PortmapDatabase.findDTUnameRefs(termId);

                    while (e.hasMoreElements()) {
                        PortmapEntry pme = (PortmapEntry) e.nextElement();
                        if (pme.getEquatedTarget().equals(portList[i].getPath())) {
                            add(new CommPortIdentifier(pme.getLogicalName(), (CommPort) null, portList[i].getType(), driver));
                        }
                    }
                }
            }

            PathBundle donglePorts = new PathBundle();
            donglePorts.add(SunrayInfo.getSessionDevRoot() + "/dev/term", 1);
            donglePorts.add(SunrayInfo.getSessionDevRoot() + "/dev/printers", 2);
            portList = donglePorts.getAll();

            for (i = 0; i < donglePorts.getCount(); ++i) {
                fullPath = portList[i].getPath();
                String aliasName = portList[i].getName();
                int portType = portList[i].getType();
                if (!PortmapDatabase.findByEquivName(fullPath).hasMoreElements() && !PortmapDatabase.findByALNpath(fullPath).hasMoreElements()) {
                    if (aliasName != fullPath) {
                        PortmapDatabase.add(new PortmapEntry(aliasName, fullPath));
                    }

                    add(new CommPortIdentifier(aliasName, (CommPort) null, portType, driver));
                }
            }

            e = PortmapDatabase.findSessionLocalALNs();

            while (e.hasMoreElements()) {
                PortmapEntry pme = (PortmapEntry) e.nextElement();
                add(new CommPortIdentifier(pme.getLogicalName(), (CommPort) null, pme.getALNportType(), driver));
            }
        } else {
            portList = serverPorts.getAll();

            for (i = 0; i < portList.length; ++i) {
                termId = portList[i].getPath();
                fullPath = portList[i].getName();
                int portType = portList[i].getType();
                e = PortmapDatabase.findByEquivName(termId);
                if (e.hasMoreElements()) {
                    while (e.hasMoreElements()) {
                        PortmapEntry pme = (PortmapEntry) e.nextElement();
                        if (pme.isSessionIndependent() && !pme.isHidden()) {
                            add(new CommPortIdentifier(pme.getLogicalName(), (CommPort) null, portType, driver));
                        }
                    }
                } else {
                    add(new CommPortIdentifier(termId, (CommPort) null, portType, driver));
                }
            }
        }

        if (Unix.isSuperUser()) {
            e = PortmapDatabase.findDTUspecificALNs();

            while (e.hasMoreElements()) {
                PortmapEntry pme = (PortmapEntry) e.nextElement();
                termId = PortmapDatabase.DTUnameToTerminalId(pme.getDTUname());
                if (termId != null && SunrayInfo.isDTUonline(termId)) {
                    add(new CommPortIdentifier(pme.getLogicalName(), (CommPort) null, pme.getALNportType(), driver));
                }
            }
        }

    }

    public static Enumeration getCommPortIdentifiers() {
        return PortmapDatabase.getCommPortIdentifiers();
    }

    public static void add(CommPortIdentifier cpi) {
        PortmapDatabase.add(cpi);
    }

    public static String translatePortname(String portName) throws IOException {
        return PortmapDatabase.translatePortname(portName);
    }
}
