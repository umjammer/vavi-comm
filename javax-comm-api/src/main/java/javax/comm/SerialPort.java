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
 * An RS-232 serial communications port. SerialPort describes
 * the low-level interface to a serial communications port made available
 * by the underlying system. SerialPort defines the minimum
 * required functionality for serial communications ports.
 *
 * @author Jagane Sundar
 * @see javax.comm.CommPort
 * @see javax.comm.CommPortIdentifier
 */
public abstract class SerialPort extends CommPort {

    /**
     * 5 data bit format.
     */
    public static final int DATABITS_5 = 5;

    /**
     * 6 data bit format.
     */
    public static final int DATABITS_6 = 6;

    /**
     * 7 data bit format.
     */
    public static final int DATABITS_7 = 7;

    /**
     * 8 data bit format.
     */
    public static final int DATABITS_8 = 8;

    /**
     * Number of STOP bits - 1.
     */
    public static final int STOPBITS_1 = 1;

    /**
     * Number of STOP bits - 2.
     */
    public static final int STOPBITS_2 = 2;

    /**
     * Number of STOP bits - 1-1/2. Some UARTs permit 1-1/2 STOP
     * bits only with 5 data bit format, but permit 1 or 2 STOP bits with any
     * format.
     */
    public static final int STOPBITS_1_5 = 3;

    /**
     * No parity bit.
     */
    public static final int PARITY_NONE = 0;

    /**
     * ODD parity scheme. The parity bit is added so there are an odd
     * number of TRUE bits.
     */
    public static final int PARITY_ODD = 1;

    /**
     * EVEN parity scheme. The parity bit is added so there are an even
     * number of TRUE bits.
     */
    public static final int PARITY_EVEN = 2;

    /**
     * MARK parity scheme.
     */
    public static final int PARITY_MARK = 3;

    /**
     * SPACE parity scheme.
     */
    public static final int PARITY_SPACE = 4;

    /**
     * Flow control off.
     */
    public static final int FLOWCONTROL_NONE = 0;

    /**
     * RTS/CTS flow control on input.
     */
    public static final int FLOWCONTROL_RTSCTS_IN = 1;

    /**
     * RTS/CTS flow control on output.
     */
    public static final int FLOWCONTROL_RTSCTS_OUT = 2;

    /**
     * XON/XOFF flow control on input.
     */
    public static final int FLOWCONTROL_XONXOFF_IN = 4;

    /**
     * XON/XOFF flow control on output.
     */
    public static final int FLOWCONTROL_XONXOFF_OUT = 8;

    /**
     * Gets the currently configured baud rate.
     *
     * @return integer value indicating the baud rate
     */
    public abstract int getBaudRate();

    /**
     * Gets the currently configured number of data bits.
     *
     * @return integer that can be equal to DATABITS_5, DATABITS_6,
     * DATABITS_7, or DATABITS_8
     */
    public abstract int getDataBits();

    /**
     * Gets the currently defined stop bits.
     *
     * @return integer that can be equal to STOPBITS_1,
     * STOPBITS_2, or STOPBITS_1_5
     */
    public abstract int getStopBits();

    /**
     * Get the currently configured parity setting.
     *
     * @return integer that can be equal to PARITY_NONE,
     * PARITY_ODD, PARITY_EVEN, PARITY_MARK or PARITY_SPACE.
     */
    public abstract int getParity();

    /**
     * Sends a break of {@code millis} milliseconds duration.
     * Note that it may not be possible to time the duration of the break
     * under certain Operating Systems. Hence this parameter is advisory.
     *
     * @param millis duration of break to send
     */
    public abstract void sendBreak(int millis);

    /**
     * Sets the flow control mode.
     *
     * @param flowcontrol Can be a bitmask combination of
     *                    <ul>
     *                    <li>{@code FLOWCONTROL_NONE}:          no flow control</li>
     *                    <li>{@code FLOWCONTROL_RTSCTS_IN}:     RTS/CTS (hardware) flow control for input</li>
     *                    <li>{@code FLOWCONTROL_RTSCTS_OUT}:	RTS/CTS (hardware) flow control for output</li>
     *                    <li>{@code FLOWCONTROL_XONXOFF_IN}:	XON/XOFF (software) flow control for input</li>
     *                    <li>{@code FLOWCONTROL_XONXOFF_OUT}:	XON/XOFF (software) flow control for output</li>
     *                    </ul>
     * @throws javax.comm.UnsupportedCommOperationException if any of the
     *                                                      flow control mode was not supported by the underline
     *                                                      OS, or if input and output flow control are set to
     *                                                      different values, i.e. one hardware and one software.
     *                                                      The flow control mode will revert to the
     *                                                      value before the call was made.
     */
    public abstract void setFlowControlMode(int flowcontrol) throws UnsupportedCommOperationException;

    /**
     * Gets the currently configured flow control mode.
     *
     * @return an integer bitmask of the modes {@code FLOWCONTROL_NONE},
     * {@code FLOWCONTROL_RTSCTS_IN}, {@code FLOWCONTROL_RTSCTS_OUT},
     * {@code FLOWCONTROL_XONXOFF_IN}, and {@code FLOWCONTROL_XONXOFF_OUT}.
     */
    public abstract int getFlowControlMode();

    /**
     * Set the Receive Fifo trigger level
     * If the uart has a FIFO and if it can have programmable trigger levels,
     * then this method will cause the uart to raise an interrupt after trigger
     * bytes have been received.
     *
     * @param trigger level
     * @deprecated This was advisory only.
     */
    @Deprecated
    public void setRcvFifoTrigger(int trigger) {
    }

    /**
     * Sets serial port parameters.
     *
     * @param baudrate If the baudrate passed in by the application is unsupported by the
     *                 driver, the driver will throw an UnsupportedCommOperationException
     * @param dataBits <ul>
     *                 <li>{@code DATABITS_5}:		5 bits</li>
     *                 <li>{@code DATABITS_6}:		6 bits</li>
     *                 <li>{@code DATABITS_7}:		7 bits</li>
     *                 <li>{@code DATABITS_8}:		8 bits</li>
     *                 </ul>
     * @param stopBits <ul>
     *                 <li>{@code STOPBITS_1}:		1 stop bit</li>
     *                 <li>{@code STOPBITS_2}:		2 stop bits</li>
     *                 <li>{@code STOPBITS_1_5}:	1.5 stop bits</li>
     *                 </ul>
     * @param parity   <ul>
     *                 <li>{@code PARITY_NONE}:		no parity</li>
     *                 <li>{@code PARITY_ODD}:		odd parity</li>
     *                 <li>{@code PARITY_EVEN}:		even parity</li>
     *                 <li>{@code PARITY_MARK}:		mark parity</li>
     *                 <li>{@code PARITY_SPACE}:	space parity</li>
     *                 </ul>
     * @throws UnsupportedCommOperationException if any of the above parameters are specified incorrectly.
     *                                           All four of the parameters will revert to the
     *                                           values before the call was made.
     *                                           DEFAULT: 9600 baud, 8 data bits, 1 stop bit, no parity
     */
    public abstract void setSerialPortParams(int baudrate, int dataBits, int stopBits, int parity) throws UnsupportedCommOperationException;

    /**
     * Sets or clears the DTR (Data Terminal Ready) bit in the UART,
     * if supported by the underlying implementation.
     *
     * @param dtr <ul>
     *            <li>{@code true}:	set DTR</li>
     *            <li>{@code false}:	clear DTR</li>
     *            </ul>
     */
    public abstract void setDTR(boolean dtr);

    /**
     * Gets the state of the DTR (Data Terminal Ready) bit in the UART,
     * if supported by the underlying implementation.
     */
    public abstract boolean isDTR();

    /**
     * Sets or clears the RTS (Request To Send) bit in the UART,
     * if supported by the underlying implementation.
     *
     * @param rts <ul>
     *            <li>{@code true}:	set RTS</li>
     *            <li>{@code false}:	clear RTS</li>
     *            </ul>
     */
    public abstract void setRTS(boolean rts);

    /**
     * Gets the state of the RTS (Request To Send) bit in the UART,
     * if supported by the underlying implementation.
     */
    public abstract boolean isRTS();

    /**
     * Gets the state of the CTS (Clear To Send) bit in the UART,
     * if supported by the underlying implementation.
     */
    public abstract boolean isCTS();

    /**
     * Gets the state of the DSR (Data Set Ready) bit in the UART,
     * if supported by the underlying implementation.
     */
    public abstract boolean isDSR();

    /**
     * Gets the state of the RI (Ring Indicator) bit in the UART,
     * if supported by the underlying implementation.
     */
    public abstract boolean isRI();

    /**
     * Gets the state of the CD (Carrier Detect) bit in the UART,
     * if supported by the underlying implementation.
     */
    public abstract boolean isCD();

    /**
     * Registers a {@code SerialPortEventListener} object to listen
     * for {@code SerialEvent}s.
     * Interest in specific events may
     * be expressed using the {@code notifyOn}<I>XXX</I> calls. The
     * {@code serialEvent} method of {@code SerialPortEventListener}
     * will be called with a {@code SerialEvent} object describing
     * the event.
     * <p>
     * The current implementation only allows one listener per {@code SerialPort}.
     * Once a listener is registered, subsequent call attempts to {@code addEventListener}
     * will throw a TooManyListenersException without effecting the listener already registered.
     * <p>
     * All the events received by this listener are generated by one
     * dedicated thread that belongs to the SerialPort object. After the port
     * is closed, no more event will be generated. Another call to
     * {@code open()} of the port's {@code CommPortIdentifier}
     * object will return a new {@code CommPort} object, and the {@code lsnr}
     * has to be added again to the new {@code CommPort} object to
     * receive event from this port.
     *
     * @param lsnr The {@code SerialPortEventListener} object
     *             whose {@code serialEvent} method will be called
     *             with a {@code SerialEvent} describing the event.
     * @throws java.util.TooManyListenersException If an initial attempt to attach a listener succeeds,
     *                                             subsequent attempts will throw
     *                                             TooManyListenersException without effecting
     *                                             the first listener.
     */
    public abstract void addEventListener(SerialPortEventListener lsnr) throws TooManyListenersException;

    /**
     * Deregisters event listener registered using {@code addEventListener}.
     * <p>
     * This is done automatically at port close.
     */
    public abstract void removeEventListener();

    /**
     * Expresses interest in receiving notification when input data is available.
     * This may be used to drive asynchronous input. When data is
     * available in the input buffer, this event is propagated to
     * the listener registered using {@code addEventListener}.
     * <p>
     * The event will be generated once when new data arrive at the serial
     * port. Even if the user doesn't read the data, it won't be generated
     * again until next time new data arrive.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnDataAvailable(boolean enable);

    /**
     * Expresses interest in receiving notification when the output buffer
     * is empty. This may be used to drive asynchronous output. When the
     * output buffer becomes empty, this event is propagated to the listener
     * registered using {@code addEventListener}.
     * <p>
     * The event will be generated after a write is completed, when the system
     * buffer becomes empty again.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnOutputEmpty(boolean enable);

    /**
     * Expresses interest in receiving notification
     * when the CTS (Clear To Send) bit changes.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnCTS(boolean enable);

    /**
     * Expresses interest in receiving notification
     * when the DSR (Data Set Ready) bit changes.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnDSR(boolean enable);

    /**
     * Expresses interest in receiving notification
     * when the RI (Ring Indicator) bit changes.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnRingIndicator(boolean enable);

    /**
     * Expresses interest in receiving notification
     * when the CD (Carrier Detect) bit changes.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnCarrierDetect(boolean enable);

    /**
     * Expresses interest in receiving notification
     * when there is an overrun error.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnOverrunError(boolean enable);

    /**
     * Expresses interest in receiving notification when
     * there is a parity error.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnParityError(boolean enable);

    /**
     * Expresses interest in receiving notification when
     * there is a framing error.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnFramingError(boolean enable);

    /**
     * Expresses interest in receiving notification
     * when there is a break interrupt on the line.
     * <p>
     * This notification is hardware dependent and may not be supported
     * by all implementations.
     *
     * @param enable <ul>
     *               <li>true:	enable notification</li>
     *               <li>false:	disable notification</li>
     *               </ul>
     */
    public abstract void notifyOnBreakInterrupt(boolean enable);
}
