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

class Alias {

    private String unitNbr = "";
    private String basename = "";
    private final String original;

    public Alias(String name) {
        this.original = name;
        int p = -1;

        for (int i = name.length() - 1; i >= 0; --i) {
            if (name.charAt(i) >= '0' && name.charAt(i) <= '9') {
                p = i;
            }
        }

        if (p != -1) {
            this.basename = name.substring(0, p);
            this.unitNbr = name.substring(p);
        } else {
            this.basename = name;
        }

    }

    public String getOriginal() {
        return this.original;
    }

    public String getBasename() {
        return this.basename;
    }

    public boolean matchesWildcard(String name) {
        return name.equals(this.basename);
    }

    public int getUnitNbr() {
        return Integer.parseInt(this.unitNbr);
    }

    public String appendAliasUnitNbr(String wild) {
        return wild + this.unitNbr;
    }
}
