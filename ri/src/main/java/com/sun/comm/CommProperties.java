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

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;
import java.util.StringTokenizer;


public class CommProperties {

    private static final Properties commProps = new Properties();
    private static String propFilename = null;

    public static String getProperty(String propName) {
        return commProps.getProperty(propName);
    }

    public static String getPropFilename() {
        return propFilename;
    }

    private static String findPropFile(String filename) {
        if ((new File(filename)).exists()) {
            return filename;
        } else {
            StringTokenizer st = new StringTokenizer(System.getProperty("java.class.path"), File.pathSeparator);

            File p;
            do {
                if (!st.hasMoreTokens()) {
                    String defaultPath = System.getProperty("java.home") + File.separator + "lib" + File.separator + filename;
                    if ((new File(defaultPath)).exists()) {
                        return defaultPath;
                    }

                    defaultPath = System.getProperty("java.home") + File.separator + "jre" + File.separator + "lib" + File.separator + filename;
                    if ((new File(defaultPath)).exists()) {
                        return defaultPath;
                    }

                    return null;
                }

                p = null;
                File f = new File(st.nextToken());
                if (f.exists()) {
                    if (f.isDirectory()) {
                        p = new File(f.getPath() + File.separator + filename);
                    } else if (f.getParent() != null) {
                        p = new File(f.getParent() + File.separator + filename);
                    }
                }
            } while (!p.exists());

            return p.getPath();
        }
    }

    static {
        try {
            propFilename = findPropFile("javax.comm.properties");
            if (propFilename != null) {
                commProps.load(new BufferedInputStream(new FileInputStream(propFilename)));
            } else {
                System.err.println("javax.comm:  Can't find javax.comm.properties!");
            }
        } catch (Exception e) {
            System.err.println("javax.comm:  Error loading javax.comm.properties!");
            System.err.println(e.getMessage());
        }
    }
}
