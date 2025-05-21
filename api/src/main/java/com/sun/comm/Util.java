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

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

import static java.lang.System.getLogger;


public class Util {

    private static final Logger logger = getLogger(Util.class.getName());

    public static void hexdump(byte[] buf, int size) {
        int bufoffset = 0;
        logger.log(Level.DEBUG, "\nDumping " + size + " bytes from input buffer:\n");
        int extraLoop = 0;
        if (size % 16 != 0) {
            extraLoop = 1;
        }

        for (int i = 0; i < size / 16 + extraLoop; ++i) {
            String addr = Integer.toHexString(bufoffset);
            addr = switch (addr.length()) {
                case 0 -> "0000" + addr;
                case 1 -> "000" + addr;
                case 2 -> "00" + addr;
                case 3 -> "0" + addr;
                default -> addr;
            };

            System.out.print(addr + ": ");

            int j;
            for (j = 0; j < 16; ++j) {
                String c = "";
                if (j >= size - i * 16) {
                    c = "00";
                } else {
                    c = Integer.toHexString(buf[j + bufoffset]);
                }

                if (c.length() < 2) {
                    c = "0" + c;
                } else if (c.length() > 2) {
                    c = c.substring(6);
                }

                System.out.print(c + " ");
                if ((j + 1) % 8 == 0) {
                    System.out.print(" ");
                }
            }

            for (j = 0; j < 16; ++j) {
                if (j >= size - i * 16) {
                    System.out.print('.');
                } else {
                    char c = (char) buf[j + bufoffset];
                    int n = buf[j + bufoffset];
                    if (n < 32 || n > 127) {
                        c = '.';
                    }

                    System.out.print(c);
                }
            }

            System.out.println();
            bufoffset += 16;
        }

        System.out.println();
    }
}
