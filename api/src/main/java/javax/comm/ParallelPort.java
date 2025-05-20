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

import java.util.TooManyListenersException;


/**
 * A parallel communications port. ParallelPort describes
 * the low-level interface to a parallel communications port made available
 * by the underlying system. ParallelPort defines the minimum
 * required functionality for parallel communications ports.
 *
 * @author Jagane Sundar
 * @see javax.comm.CommPort
 * @see javax.comm.CommPortIdentifier
 */
public abstract class ParallelPort extends CommPort {

    /**
     * Picks the best available mode.
     */
    public static final int LPT_MODE_ANY = 0;

    /**
     * Compatibility mode. Unidirectional.
     */
    public static final int LPT_MODE_SPP = 1;

    /**
     * Byte mode. Bi-directional.
     */
    public static final int LPT_MODE_PS2 = 2;

    /**
     * Extended parallel port.
     */
    public static final int LPT_MODE_EPP = 3;

    /**
     * Enhanced capabilities port.
     */
    public static final int LPT_MODE_ECP = 4;

    /**
     * Nibble Mode. Bi-directional. HP Bi-tronics. 4 bits at a time.
     * <p>
     * Since CommAPI 1.1
     */
    public static final int LPT_MODE_NIBBLE = 5;

    /**
     * Registers a ParallelPortEventListener object for
     * ParallelPortEvents. Interest in specific events
     * may be expressed by using the notifyOnError and
     * notifyOnBuffer methods.
     * <p>
     * Only one listener per ParallelPort is supported.
     * Calling addEventListener multiple times will simply
     * replace the current ParallelPortEventListener object.
     * <p>
     * After the port is closed, no more event will be generated. Another
     * call to open() of the port's
     * CommPortIdentifier
     * object will return a new CommPort object, and the lsnr
     * has to be added again to the new CommPort object to
     * receive event from this port.
     *
     * @param lsnr A ParallelPortEventListener object
     *             whose parallelEvent method will be called
     *             to indicate an event.
     *             <p>
     *             </P>
     * @throws java.util.TooManyListenersException If an initial attempt to
     *                                             attach a listener succeeds, subsequent
     *                                             attempts will throw TooManyListenersException
     *                                             without effecting the first listener.
     */
    public abstract void addEventListener(ParallelPortEventListener lsnr) throws TooManyListenersException;

    /**
     * Deregisters event listener registered using addEventListener.
     * This is done automatically when a port is closed.
     */
    public abstract void removeEventListener();

    /**
     * Expresses interest in being notified of port errors.
     *
     * @param notify enable or disable error notification based on whether
     *               notify is true or false
     */
    public abstract void notifyOnError(boolean notify);

    /**
     * Expresses interest in being notified when the output buffer is empty.
     *
     * @param notify true enables notification;
     *               false disables notification.
     */
    public abstract void notifyOnBuffer(boolean notify);

    /**
     * Gets the number of bytes available in the output buffer.
     *
     * @return integer value corresponding to the number of bytes available
     * in the output buffer
     */
    public abstract int getOutputBufferFree();

    /**
     * Checks if the port is indicating an "Out of Paper" state.
     *
     * @return true if printer has run out of paper,
     * false if printer does not report "Out of paper".
     */
    public abstract boolean isPaperOut();

    /**
     * Checks if the port is indicating a "Printer Busy" state.
     *
     * @return true if printer is busy,
     * false if printer is idle
     */
    public abstract boolean isPrinterBusy();

    /**
     * Checks if the printer is in selected state.
     * <p>
     * Note: This method is platform dependent.
     *
     * @return true if printer is selected,
     * false if printer is in deselected mode
     */
    public abstract boolean isPrinterSelected();

    /**
     * Checks if the printer has timed out.
     * <p>
     * Note: This method is platform dependent.
     *
     * @return true if printer has timed out,
     * false if printer does not report "Out of paper".
     */
    public abstract boolean isPrinterTimedOut();

    /**
     * Checks if the printer has encountered an error.
     * <p>
     * Note: This method is platform dependent.
     *
     * @return true if printer has encountered an error,
     * false if printer does not report "Out of paper".
     */
    public abstract boolean isPrinterError();

    /**
     * Restarts output after an error.
     */
    public abstract void restart();

    /**
     * Suspends output.
     */
    public abstract void suspend();

    /**
     * Gets the currently configured mode.
     *
     * @return mode returned is one of LPT_MODE_SPP,
     * LPT_MODE_PS2, LPT_MODE_EPP, or LPT_MODE_ECP
     */
    public abstract int getMode();

    /**
     * Sets the printer port mode.
     *
     * @param mode one of LPT_MODE_ANY, LPT_MODE_SPP,
     *             LPT_MODE_PS2, LPT_MODE_EPP, or LPT_MODE_ECP
     *             <p>
     *             </P>
     * @throws javax.comm.UnsupportedCommOperationException is thrown if the
     *                                                      mode is not supported by the underline driver.
     */
    public abstract int setMode(int mode) throws UnsupportedCommOperationException;
}
