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
 * A serial port event.
 *
 * @author Jagane Sundar
 */
public class SerialPortEvent extends EventObject {

    /**
     * Deprecated.
     * <I>Replaced by getEventType method.</I>
     * The type of event.
     *
     * @deprecated
     */
    @Deprecated
    public final int eventType;

    private boolean oldValue;

    private final boolean newValue;

    /**
     * Data available at the serial port. This event will be generated once
     * when new data arrive at the serial port. Even if the user doesn't
     * read the data, it won't be generated again until next time new data
     * arrive.
     */
    public static final int DATA_AVAILABLE = 1;

    /**
     * Output buffer is empty. The event will be generated after a write is
     * completed, when the system buffer becomes empty again.
     */
    public static final int OUTPUT_BUFFER_EMPTY = 2;

    /**
     * Clear to send.
     */
    public static final int CTS = 3;

    /**
     * Data set ready.
     */
    public static final int DSR = 4;

    /**
     * Ring indicator.
     */
    public static final int RI = 5;

    /**
     * Carrier detect.
     */
    public static final int CD = 6;

    /**
     * Overrun error.
     */
    public static final int OE = 7;

    /**
     * Parity error.
     */
    public static final int PE = 8;

    /**
     * Framing error.
     */
    public static final int FE = 9;

    /**
     * Break interrupt.
     */
    public static final int BI = 10;

    /**
     * Constructs a SerialPortEvent
     * with the specified serial port, event type, old and new values.
     * Application programs should not directly create
     * SerialPortEvent objects.
     *
     * @param srcport   source parallel port
     * @param eventtype event type
     * @param oldvalue  old value
     * @param newvalue  new value
     */
    public SerialPortEvent(SerialPort srcport, int eventtype, boolean oldvalue, boolean newvalue) {
        super(srcport);
        this.eventType = eventtype;
        this.oldValue = oldValue;
        this.newValue = newvalue;
    }

    /**
     * Gets the type of this event.
     *
     * @return integer that can be equal to one of the following static variables:
     * BI,
     * CD,
     * CTS,
     * DATA_AVAILABLE,
     * DSR,
     * FE,
     * OE,
     * OUTPUT_BUFFER_EMPTY,
     * PE or
     * RI.
     * @since CommAPI 1.1
     */
    public int getEventType() {
        return this.eventType;
    }

    /**
     * Gets the new value of the state change that caused
     * the SerialPortEvent to be propagated.
     * For example, when the CD bit changes, newValue
     * reflects the new value of the CD bit.
     */
    public boolean getNewValue() {
        return this.newValue;
    }

    /**
     * Gets the old value of the state change that caused
     * the SerialPortEvent to be propagated.
     * For example, when the CD bit changes, oldValue
     * reflects the old value of the CD bit.
     */
    public boolean getOldValue() {
        return this.oldValue;
    }
}
