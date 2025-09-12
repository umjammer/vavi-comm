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

public class SunrayInfo {

    public static String getSessionTerminalId() {
        return System.getenv("UTDEV");
    }

    public static String getSessionDevRoot() {
        return System.getenv("UTDEVROOT");
    }

    public static String getDTUdevRoot(String terminalId) {
        if (terminalId == null) {
            return null;
        }
        return "/tmp/SUNWut/units/" + terminalId;
    }

    public static boolean isDTUonline(String terminalId) {
        String dtuDevRoot = getDTUdevRoot(terminalId);
        if (dtuDevRoot == null) {
            return false;
        }
        return new File(dtuDevRoot).exists();
    }

    public static boolean isSessionActive() {
        return "TRUE".equals(System.getenv("SUN_SUNRAY_SESSION"));
    }
}
