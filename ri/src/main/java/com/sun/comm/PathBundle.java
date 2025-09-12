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
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Vector;


public class PathBundle {

    private File file;
    private int type;
    private final List<PathBundle> rootPathVector = new ArrayList<>();
    private boolean rootPort = false;

    public PathBundle() {
        this.rootPort = true;
    }

    private PathBundle(File file, int type, PathBundle rootPort) {
        this.file = file;
        this.type = type;
        rootPort.addToVector(this);
    }

    private void addToVector(PathBundle phyPort) {
        this.rootPathVector.add(phyPort);
    }

    public void add(String pathName, int type) {
        File baseFile = new File(pathName);
        if (baseFile.exists()) {
            if (baseFile.isDirectory()) {
                File[] files = baseFile.listFiles();

                for (File value : files) {
                    if (Unix.isDevLink(value.getPath())) {
                        new PathBundle(value, type, this);
                    }
                }
            } else if (Unix.isDevLink(baseFile.getPath())) {
                new PathBundle(baseFile, type, this);
            }
        }
    }

    public PathBundle[] getAll() {
        PathBundle[] pathList;
        if (this.rootPort) {
            int portNbr = 0;
            pathList = new PathBundle[this.rootPathVector.size()];

            for (PathBundle rootPath : this.rootPathVector) {
                pathList[portNbr++] = rootPath;
            }
        } else {
            pathList = new PathBundle[] {this};
        }

        return pathList;
    }

    public File getFile() {
        return this.file;
    }

    public int getType() {
        return this.type;
    }

    public String getPath() {
        return this.file.getPath();
    }

    public String getName() {
        return this.file.getName();
    }

    public int getCount() {
        return this.rootPort ? this.rootPathVector.size() : 1;
    }

    public void clear() {
        if (this.rootPort) {
            this.rootPathVector.clear();
        }
    }
}
