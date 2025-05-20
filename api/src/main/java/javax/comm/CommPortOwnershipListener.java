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

import java.util.EventListener;


/**
 * Propagates various communications port ownership events.
 * When a port is opened, a CommPortOwnership event
 * of type PORT_OWNED will be propagated.
 * When a port is closed, a CommPortOwnership event
 * of type PORT_UNOWNED will be propagated.
 * <p>
 * Multiple applications that are seeking ownership of a communications
 * port can resolve their differences as follows:
 * <p>
 * ABCapp calls open and takes ownership of port.
 * <p>
 * XYZapp calls open sometime later.
 * <p>
 * While processing XYZapp's open,
 * CommPortIdentifier will propagate a CommPortOwnership
 * event with the event type PORT_OWNERSHIP_REQUESTED.
 * <p>
 * If ABCapp is registered to listen to these events and if it is willing
 * to give up ownership, it calls close from within the
 * event callback.
 * <p>
 * After the event has been fired, CommPortIdentifier checks
 * to see if ownership was given up, and if so, turns over ownership
 * of the port to XYZapp by returning success from open.
 * <p>
 * Note: When a close is called from within
 * a CommPortOwnership event callback,
 * a new CommPortOwnership event will
 *
 * <I>not</I>
 * be generated.
 *
 * @author Jagane Sundar
 * @version 1.9, 21 Jan 1998
 * @see javax.comm.CommPort
 * @see javax.comm.CommPortIdentifier
 * @see EventListener
 */
public interface CommPortOwnershipListener extends EventListener {

    /**
     * The port just went from unowned to owned state,
     * when an application successfully called CommPortIdentifier.open.
     */
    int PORT_OWNED = 1;

    /**
     * The port just went from owned to unowned state,
     * when the port's owner called CommPort.close.
     */
    int PORT_UNOWNED = 2;

    /**
     * Ownership contention. The port is owned by one application
     * and another application wants ownership. If the owner of this
     * port is listening to this event, it can call
     * CommPort.close during the processing
     * of this event and thereby give up ownership of the port.
     */
    int PORT_OWNERSHIP_REQUESTED = 3;

    /**
     * Propagates a CommPortOwnership event.
     * This method will be called with the type set to one of
     * the variables PORT_OWNED, PORT_UNOWNED,
     * or PORT_OWNERSHIP_REQUESTED.
     */
    void ownershipChange(int var1);
}
