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

package javax.comm;

import java.util.EventObject;


/**
 * A parallel port event.
 *
 * @author Jagane Sundar
 */
public class ParallelPortEvent extends EventObject {

    /**
     * Deprecated.
     * <I>Replaced by getEventType method.</I>
     * For compatibility with version 1.0 of the CommAPI only.
     *
     * @deprecated
     */
    @Deprecated
    public final int eventType;

    private boolean oldValue;

    private final boolean newValue;

    /**
     * An error occurred on the port.
     */
    public static final int PAR_EV_ERROR = 1;

    /**
     * The port's output buffer is empty.
     */
    public static final int PAR_EV_BUFFER = 2;

    /**
     * Constructs a ParallelPortEvent
     * with the specified parallel port, event type, old and new values.
     * Application programs should not directly create
     * ParallelPortEvent objects.
     *
     * @param srcport   source parallel port
     * @param eventtype event type
     * @param oldvalue  old value
     * @param newvalue  new value
     */
    public ParallelPortEvent(ParallelPort srcport, int eventtype, boolean oldvalue, boolean newvalue) {
        super(srcport);
        this.eventType = eventtype;
        this.oldValue = oldValue;
        this.newValue = newvalue;
    }

    /**
     * Gets the type of this event.
     *
     * @return integer that can be either PAR_EV_ERROR
     * or PAR_EV_BUFFER
     * @since CommAPI 1.1
     */
    public int getEventType() {
        return this.eventType;
    }

    /**
     * Gets the new value of the state change that caused
     * the ParallelPortEvent to be propagated.
     */
    public boolean getNewValue() {
        return this.newValue;
    }

    /**
     * Gets the old value of the state change that caused
     * the ParallelPortEvent to be propagated.
     */
    public boolean getOldValue() {
        return this.oldValue;
    }
}
