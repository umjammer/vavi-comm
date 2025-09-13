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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import javax.comm.CommPortIdentifier;

import static java.lang.System.getLogger;


class PortmapDatabase {

    private static final Logger logger = getLogger(PortmapDatabase.class.getName());

    private static final List<PortmapEntry> portMapEntries = new ArrayList<>();
    private static final List<CommPortIdentifier> commPortIdentifiers = new ArrayList<>();

    public static void loadPortmapFile(String portMapFilename) throws IOException {
        portMapEntries.clear();
        commPortIdentifiers.clear();
        if (portMapFilename != null && !portMapFilename.isEmpty()) {
            File f = new File(portMapFilename);
            if (f.isFile() && f.canRead()) {
                BufferedReader br = new BufferedReader(new FileReader(f));
                String srcLine;
                int lineNbr = 0;

                while (true) {
                    do {
                        do {
                            if ((srcLine = br.readLine()) == null) {
                                br.close();
                                return;
                            }

                            ++lineNbr;
                        } while (srcLine.startsWith("#"));
                    } while (srcLine.trim().isEmpty());

                    try {
                        portMapEntries.add(new PortmapEntry(srcLine));
                    } catch (IOException e) {
                        if (System.getProperty("debug_portmap") != null && e.getMessage() != null) {
                            System.err.println("\n** [javax.comm: Encountered error during parsing portmap properties]\n" +
                                    "**  File: " + portMapFilename + "\n" +
                                    "**  Line #" + lineNbr + ":  \"" + srcLine.trim() + "\"\n" +
                                    "**  << " + e.getMessage() + " >>\n");
                        }
                    }
                }
            } else {
                throw new IOException();
            }
        }
    }

    public static String translatePortname(String portName) throws IOException {
        PortmapEntry pme = findByLogicalName(portName);
        if (pme != null && !pme.isDTUalias()) {
            if (!pme.isAssignedToDTU()) {
                if (!pme.isDTUspecificALN() && !pme.isSessionLocalALN()) {
                    return pme.getEquatedTarget();
                }

                return pme.getALNpath();
            }

            String pmeDTUterminalId = findByLogicalName(pme.getDTUname()).getDTUterminalId();
            if (SunrayInfo.getSessionTerminalId().equals(pmeDTUterminalId)) {
                return pme.getEquatedTarget();
            }
        }

        return portName;
    }

    public static void add(CommPortIdentifier cpi) {
        commPortIdentifiers.add(cpi);
    }

    public static void add(PortmapEntry pme) {
        portMapEntries.add(pme);
    }

    public static Enumeration<CommPortIdentifier> getCommPortIdentifiers() {
        return Collections.enumeration(commPortIdentifiers);
    }

    public static Iterable<PortmapEntry> elements() {
        return portMapEntries;
    }

    public static void dump() {
        for (PortmapEntry portMapEntry : portMapEntries) {
            logger.log(Level.DEBUG, portMapEntry);
        }
    }

    public static String DTUnameToTerminalId(String dtuName) {
        for (PortmapEntry pme : portMapEntries) {
            if (pme.isDTUalias() && dtuName.equals(pme.getDTUname())) {
                return pme.getDTUterminalId();
            }
        }
        return null;
    }

    public static String terminalIdToDTUname(String terminalId) {
        for (PortmapEntry pme : portMapEntries) {
            if (pme.isDTUalias() && terminalId.equals(pme.getDTUterminalId())) {
                return pme.getDTUname();
            }
        }
        return null;
    }

    public static PortmapEntry findByLogicalName(Alias alias) {
        for (PortmapEntry pme : portMapEntries) {
            if (alias.getBasename().equals(pme.getLogicalName())) {
                return pme;
            }
        }
        return null;
    }

    public static PortmapEntry findByLogicalName(String aliasName) {
        for (PortmapEntry pme : portMapEntries) {
            if (aliasName.equals(pme.getLogicalName())) {
                return pme;
            }
        }
        return null;
    }

    public static Iterable<PortmapEntry> findByEquivName(String equatedName) {
        List<PortmapEntry> v = new ArrayList<>();
        for (PortmapEntry pme : portMapEntries) {
            if (equatedName.equals(pme.getEquatedTarget())) {
                v.add(pme);
            }
        }

        return v;
    }

    public static Iterable<PortmapEntry> findByALNpath(String alnPath) {
        List<PortmapEntry> v = new ArrayList<>();
        for (PortmapEntry pme : portMapEntries) {
            if (alnPath.equals(pme.getALNpath())) {
                v.add(pme);
            }
        }

        return v;
    }

    public static Iterable<PortmapEntry> findDTUnameRefs(String dtuname) {
        List<PortmapEntry> v = new ArrayList<>();
        for (PortmapEntry pme : portMapEntries) {
            if (pme.isGloballyVisible() || (pme.getDTUname() != null && pme.getDTUname().equals(dtuname))) {
                v.add(pme);
            }
        }

        return v;
    }

    public static Iterable<PortmapEntry> findSessionLocalALNs() {
        List<PortmapEntry> v = new ArrayList<>();
        for (PortmapEntry pme : portMapEntries) {
            if (pme.isSessionLocalALN()) {
                v.add(pme);
            }
        }

        return v;
    }

    public static Iterable<PortmapEntry> findDTUspecificALNs() {
        List<PortmapEntry> v = new ArrayList<>();
        for (PortmapEntry pme : portMapEntries) {
            if (pme.isDTUspecificALN()) {
                v.add(pme);
            }
        }

        return v;
    }
}
