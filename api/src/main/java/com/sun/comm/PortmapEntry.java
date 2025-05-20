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
import java.util.StringTokenizer;


class PortmapEntry {

    private String logicalName = null;
    private String equatedName = null;
    private String terminalId = null;
    private String dtuName = null;
    private Alias alnAlias = null;
    private String alnPath = null;
    private int alnPortType = 0;
    private boolean dtuAlias;
    private boolean assignedToDTU;
    private boolean dtuSpecificALN;
    private boolean sessionLocalALN;
    private boolean sessionIndependent;
    private boolean hidingAlias;
    private boolean globallyVisible;

    PortmapEntry(String line) throws IOException {
        String op = null;
        int i;
        if ((i = line.indexOf(35)) != -1) {
            line = line.substring(0, i);
        }

        StringTokenizer st;
        if (line.indexOf(61) == -1) {
            st = new StringTokenizer(line, " \t");
            if (st.hasMoreTokens()) {
                this.logicalName = st.nextToken();
            }

            if (st.hasMoreTokens()) {
                op = st.nextToken();
            }

            if (st.hasMoreTokens()) {
                this.equatedName = st.nextToken();
            }
        } else {
            StringBuffer sb = new StringBuffer(line);
            op = "=";

            while ((i = sb.toString().indexOf(" ")) > 0 || (i = sb.toString().indexOf("\t")) > 0) {
                sb.deleteCharAt(i);
            }

            st = new StringTokenizer(sb.toString(), "=");
            this.logicalName = st.nextToken();
            if (st.hasMoreTokens()) {
                this.equatedName = st.nextToken();
            }
        }

        Enumeration e;
        if (!this.logicalName.equals("[hide]")) {
            e = PortmapDatabase.elements();

            while (e.hasMoreElements()) {
                PortmapEntry pme = (PortmapEntry) e.nextElement();
                if (pme.getLogicalName().equals(this.logicalName)) {
                    throw new IOException("Duplicate definition enountered");
                }
            }
        } else {
            this.equatedName = op;
            op = "=";
        }

        if (op.equals("=")) {
            Alias alias = new Alias(this.equatedName);
            if (isTerminalId(this.equatedName)) {
                this.dtuAlias = true;
                this.dtuName = this.logicalName;
                this.terminalId = formatTerminalId(this.equatedName);
                if (!SunrayInfo.isDTUonline(this.terminalId)) {
                    throw new IOException("DTU not found");
                } else {
                    e = PortmapDatabase.elements();

                    PortmapEntry pme;
                    do {
                        if (!e.hasMoreElements()) {
                            return;
                        }

                        pme = (PortmapEntry) e.nextElement();
                    } while (!pme.getDTUterminalId().equals(this.terminalId));

                    throw new IOException("Duplicate DTU alias enountered");
                }
            }

            if (this.equatedName.indexOf(58) == -1) {
                if (alias.matchesWildcard("utcom")) {
                    if (!SunrayInfo.isSessionActive()) {
                        throw new IOException();
                    }

                    this.sessionLocalALN = true;
                    this.alnAlias = alias;
                    this.alnPortType = 1;
                    this.alnPath = this.getDonglePortPath(this.alnAlias, this.alnPortType, (String) null);
                    return;
                }

                if (alias.matchesWildcard("utprt")) {
                    if (!SunrayInfo.isSessionActive()) {
                        throw new IOException();
                    }

                    this.sessionLocalALN = true;
                    this.alnAlias = alias;
                    this.alnPortType = 2;
                    this.alnPath = this.getDonglePortPath(this.alnAlias, this.alnPortType, (String) null);
                    return;
                }

                this.sessionIndependent = true;
                if (this.logicalName.equals("[hide]")) {
                    this.hidingAlias = true;
                }

                return;
            }

            int cp = this.equatedName.indexOf(58);
            alias = new Alias(this.equatedName.substring(cp + 1));
            String termId;
            if (alias.matchesWildcard("utcom") || alias.matchesWildcard("utprt")) {
                this.dtuSpecificALN = true;
                st = new StringTokenizer(this.equatedName, ":");
                this.dtuName = st.nextToken();
                this.equatedName = st.nextToken();
                termId = PortmapDatabase.DTUnameToTerminalId(this.dtuName);
                if (termId != null) {
                    alias = new Alias(this.equatedName);
                    if (alias.matchesWildcard("utcom")) {
                        this.alnAlias = alias;
                        this.alnPortType = 1;
                        this.alnPath = this.getDonglePortPath(this.alnAlias, this.alnPortType, termId);
                        return;
                    }

                    if (alias.matchesWildcard("utprt")) {
                        this.alnAlias = alias;
                        this.alnPortType = 2;
                        this.alnPath = this.getDonglePortPath(this.alnAlias, this.alnPortType, termId);
                        return;
                    }

                    throw new IOException("Couldn't resolve ALN");
                }

                throw new IOException("Couldn't locate referenced DTU");
            }

            this.dtuName = this.equatedName.substring(0, cp);
            termId = this.equatedName.substring(cp + 1);
            if (this.dtuName.equals("*") && Unix.isDevLink(termId)) {
                this.globallyVisible = true;
                this.equatedName = termId;
                return;
            }

            this.terminalId = PortmapDatabase.DTUnameToTerminalId(this.dtuName);
            if (this.terminalId != null && Unix.isDevLink(termId)) {
                this.equatedName = termId;
                this.assignedToDTU = true;
                return;
            }
        }

        throw new IOException("Bad syntax or undefined DTU alias encountered");
    }

    private String getDonglePortPath(Alias alnAlias, int type, String termId) throws IOException {
        String devRoot;
        if (termId == null) {
            devRoot = SunrayInfo.getSessionDevRoot();
        } else {
            devRoot = SunrayInfo.getDTUdevRoot(termId);
        }

        String relDir;
        if (type == 1) {
            relDir = "/dev/term";
        } else {
            relDir = "/dev/printers";
        }

        int portIdx = alnAlias.getUnitNbr() - 1;
        if (portIdx < 0) {
            throw new IOException("Unit Nbr. out of range");
        } else {
            PathBundle donglePorts = new PathBundle();
            donglePorts.add(devRoot + relDir, type);
            PathBundle[] portList = donglePorts.getAll();
            if (portIdx >= donglePorts.getCount()) {
                throw new IOException("Port not found on USB/RS-232 adapter dongle");
            } else {
                return portList[portIdx].getPath();
            }
        }
    }

    PortmapEntry(String logicalName, String equatedName) {
        this.logicalName = logicalName;
        this.equatedName = equatedName;
        PortmapDatabase.add(this);
    }

    public Alias toAlias() {
        return new Alias(this.logicalName);
    }

    public String getLogicalName() {
        return this.logicalName;
    }

    public String getEquatedTarget() {
        return this.equatedName;
    }

    public String getDTUterminalId() {
        return this.terminalId;
    }

    public String getDTUname() {
        return this.dtuName;
    }

    public Alias getALNalias() {
        return this.alnAlias;
    }

    public int getALNportType() {
        return this.alnPortType;
    }

    public String getALNpath() {
        return this.alnPath;
    }

    private static boolean isTerminalId(String hypothetical) {
        String tmp = "";
        if (hypothetical.startsWith("IEEE802.")) {
            tmp = hypothetical.substring(8).toLowerCase();
        } else {
            String s = "";

            for (StringTokenizer st = new StringTokenizer(hypothetical, ":"); st.hasMoreTokens(); tmp = tmp + st.nextToken()) {
            }
        }

        int len = tmp.length();
        if (len != 12) {
            return false;
        } else {
            for (int i = 0; i < len; ++i) {
                if ("0123456789abcdef".indexOf(tmp.substring(i, i + 1)) == -1) {
                    return false;
                }
            }

            return true;
        }
    }

    public boolean isDTUalias() {
        return this.dtuAlias;
    }

    public boolean isAssignedToDTU() {
        return this.assignedToDTU;
    }

    public boolean isSessionIndependent() {
        return this.sessionIndependent;
    }

    public boolean isHidden() {
        return this.hidingAlias;
    }

    public boolean isSessionLocalALN() {
        return this.sessionLocalALN;
    }

    public boolean isGloballyVisible() {
        return this.globallyVisible;
    }

    public boolean isDTUspecificALN() {
        return this.dtuSpecificALN;
    }

    private static String formatTerminalId(String rawTermId) {
        String mac = "";
        if (!isTerminalId(rawTermId)) {
            return null;
        } else {
            rawTermId = rawTermId.toLowerCase();
            if (rawTermId.startsWith("ieee802.")) {
                rawTermId = rawTermId.substring(8);
            }

            String t;
            for (StringTokenizer st = new StringTokenizer(rawTermId, ":"); st.hasMoreTokens(); mac = mac + t) {
                t = st.nextToken();
                if (t.length() < 2) {
                    t = "0" + t;
                }
            }

            return "IEEE802." + mac;
        }
    }

    public String toString() {
        String s = "";
        s = s + "PortmapEntry: " + this.logicalName + " = ";
        if (this.assignedToDTU) {
            s = s + this.equatedName + "  (DTU assigned " + this.dtuName + "{" + this.terminalId + "})";
        } else if (this.globallyVisible) {
            s = s + this.globallyVisible + "  (Globally visible to all DTUs)";
        } else if (this.sessionIndependent) {
            s = s + this.equatedName + "  (Session Independent)";
        } else if (this.dtuAlias) {
            s = s + this.terminalId + "  (DTU alias)";
        } else if (this.dtuSpecificALN) {
            s = s + this.equatedName + "  (ALN specific to \"" + this.dtuName + " =" + this.alnPath + "\")";
        } else if (this.sessionLocalALN) {
            s = s + this.equatedName + "  (Session Local ALN = " + this.alnPath + ")";
        }

        s = s + "\n";
        return s;
    }
}
