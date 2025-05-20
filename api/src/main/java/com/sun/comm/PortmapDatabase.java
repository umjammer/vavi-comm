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
import java.util.Enumeration;
import java.util.Vector;
import javax.comm.CommPortIdentifier;


class PortmapDatabase {

    private static Vector portMapEntries = new Vector();
    private static Vector commPortIdentifiers = new Vector();

    public static void loadPortmapFile(String portMapFilename) throws IOException {
        portMapEntries.clear();
        commPortIdentifiers.clear();
        if (portMapFilename != null && !portMapFilename.equals("")) {
            File f = new File(portMapFilename);
            if (f.isFile() && f.canRead()) {
                BufferedReader br = new BufferedReader(new FileReader(f));
                String srcLine = null;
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
                    } while (srcLine.trim().equals(""));

                    try {
                        portMapEntries.add(new PortmapEntry(srcLine));
                    } catch (IOException var6) {
                        if (System.getProperty("debug_portmap") != null && var6.getMessage() != null) {
                            System.err.println("\n** [javax.comm: Encountered error during parsing portmap properties]\n**  File: " + portMapFilename + "\n" + "**  Line #" + lineNbr + ":  \"" + srcLine.trim() + "\"\n" + "**  << " + var6.getMessage() + " >>\n");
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

    public static Enumeration getCommPortIdentifiers() {
        return commPortIdentifiers.elements();
    }

    public static Enumeration elements() {
        return portMapEntries.elements();
    }

    public static void dump() {
        Enumeration e = portMapEntries.elements();

        while (e.hasMoreElements()) {
            System.out.println((PortmapEntry) e.nextElement());
        }
    }

    public static String DTUnameToTerminalId(String dtuName) {
        Enumeration e = portMapEntries.elements();

        PortmapEntry pme;
        do {
            if (!e.hasMoreElements()) {
                return null;
            }

            pme = (PortmapEntry) e.nextElement();
        } while (!pme.isDTUalias() || !dtuName.equals(pme.getDTUname()));

        return pme.getDTUterminalId();
    }

    public static String terminalIdToDTUname(String terminalId) {
        Enumeration e = portMapEntries.elements();

        PortmapEntry pme;
        do {
            if (!e.hasMoreElements()) {
                return null;
            }

            pme = (PortmapEntry) e.nextElement();
        } while (!pme.isDTUalias() || !terminalId.equals(pme.getDTUterminalId()));

        return pme.getDTUname();
    }

    public static PortmapEntry findByLogicalName(Alias alias) {
        Enumeration e = portMapEntries.elements();

        PortmapEntry pme;
        do {
            if (!e.hasMoreElements()) {
                return null;
            }

            pme = (PortmapEntry) e.nextElement();
        } while (!alias.getBasename().equals(pme.getLogicalName()));

        return pme;
    }

    public static PortmapEntry findByLogicalName(String aliasName) {
        Enumeration e = portMapEntries.elements();

        PortmapEntry pme;
        do {
            if (!e.hasMoreElements()) {
                return null;
            }

            pme = (PortmapEntry) e.nextElement();
        } while (!aliasName.equals(pme.getLogicalName()));

        return pme;
    }

    public static Enumeration findByEquivName(String equatedName) {
        Vector v = new Vector();
        Enumeration e = portMapEntries.elements();

        while (e.hasMoreElements()) {
            PortmapEntry pme = (PortmapEntry) e.nextElement();
            if (equatedName.equals(pme.getEquatedTarget())) {
                v.add(pme);
            }
        }

        return v.elements();
    }

    public static Enumeration findByALNpath(String alnPath) {
        Vector v = new Vector();
        Enumeration e = portMapEntries.elements();

        while (e.hasMoreElements()) {
            PortmapEntry pme = (PortmapEntry) e.nextElement();
            if (alnPath.equals(pme.getALNpath())) {
                v.add(pme);
            }
        }

        return v.elements();
    }

    public static Enumeration findDTUnameRefs(String dtuname) {
        Vector v = new Vector();
        Enumeration e = portMapEntries.elements();

        while (true) {
            PortmapEntry pme;
            do {
                if (!e.hasMoreElements()) {
                    return v.elements();
                }

                pme = (PortmapEntry) e.nextElement();
            } while (!pme.isGloballyVisible() && (pme.getDTUname() == null || !pme.getDTUname().equals(dtuname)));

            v.add(pme);
        }
    }

    public static Enumeration findSessionLocalALNs() {
        Vector v = new Vector();
        Enumeration e = portMapEntries.elements();

        while (e.hasMoreElements()) {
            PortmapEntry pme = (PortmapEntry) e.nextElement();
            if (pme.isSessionLocalALN()) {
                v.add(pme);
            }
        }

        return v.elements();
    }

    public static Enumeration findDTUspecificALNs() {
        Vector v = new Vector();
        Enumeration e = portMapEntries.elements();

        while (e.hasMoreElements()) {
            PortmapEntry pme = (PortmapEntry) e.nextElement();
            if (pme.isDTUspecificALN()) {
                v.add(pme);
            }
        }

        return v.elements();
    }
}
