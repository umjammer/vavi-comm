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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


/**
 * A communications port. CommPort is an abstract class
 * that describes a communications port made available by the underlying
 * system. It includes high-level methods for controlling I/O that are
 * common to different kinds of communications ports. SerialPort
 * and ParallelPort are subclasses of CommPort
 * that include additional methods for low-level control of physical
 * communications ports.
 * <p>
 * There are no public constructors for CommPort. Instead
 * an application should use the static method
 * CommPortIdentifier.getPortIdentifiers to generate a list
 * of available ports. It then chooses a port from this list and calls
 * CommPortIdentifier.open to create a CommPort
 * object. Finally, it casts the CommPort object to a
 * physical communications device class like SerialPort or
 * ParallelPort.
 * <p>
 * After a communications port has been identified and opened it can
 * be configured with the methods in the low-level classes like
 * SerialPort and ParallelPort. Then an IO
 * stream can be opend for reading and writing data. Once the application
 * is done with the port, it must call the close method. Thereafter the
 * application must not call any methods in the port object. Doing so will
 * cause a java.lang.IllegalStateException to be thrown.
 *
 * @author Jagane Sundar
 * @version 1.12, 09 Mar 1998
 * @see javax.comm.CommPortIdentifier
 * @see javax.comm.ParallelPort
 * @see javax.comm.SerialPort
 */
public abstract class CommPort {

    protected String name;

    CommPort() {
    }

    /**
     * Gets the name of the communications port.
     * This name should correspond to something the user can identify,
     * like the label on the hardware.
     *
     * @return name of the port
     */
    public String getName() {
        return this.name;
    }

    /**
     * Returns a String representation of this communications port.
     *
     * @return String representation of the port
     */
    public String toString() {
        return this.name;
    }

    /**
     * Returns an input stream. This is the only way to receive data
     * from the communications port. If the port is unidirectional
     * and doesn't support receiving data, then getInputStream
     * returns null.
     * <p>
     * The read behaviour of the input stream returned by
     * getInputStream depends on combination of the
     * threshold and timeout values. The possible behaviours are
     * described in the table below:
     *
     * <TABLE>
     *
     * <TR>Threshold
     * Timeout
     * Read Buffer Size
     * Read Behaviour
     * </TR>
     *
     * <TR>
     * State
     * Value
     * State
     * Value
     * </TR>
     *
     * <TR>
     * <TD>
     * disabled
     * </TD>
     * <TD>
     * -
     * </TD>
     * <TD>
     * disabled
     * </TD>
     * <TD>
     * -
     * </TD>
     * <TD>
     * n bytes
     * </TD>
     * <TD>
     * block until any data is available
     * </TD>
     * </TR>
     *
     * <TR>
     * <TD>
     * enabled
     * </TD>
     * <TD>
     * m bytes
     * </TD>
     * <TD>
     * disabled
     * </TD>
     * <TD>
     * -
     * </TD>
     * <TD>
     * n bytes
     * </TD>
     * <TD>
     * block until min(<I>m</I>,<I>n</I>) bytes are available
     * </TD>
     * </TR>
     *
     * <TR>
     * <TD>
     * disabled
     * </TD>
     * <TD>
     * -
     * </TD>
     * <TD>
     * enabled
     * </TD>
     * <TD>
     * x ms
     * </TD>
     * <TD>
     * n bytes
     * </TD>
     * <TD>
     * block for <I>x</I> ms or until any data is available
     * </TD>
     * </TR>
     *
     * <TR>
     * <TD>
     * enabled
     * </TD>
     * <TD>
     * m bytes
     * </TD>
     * <TD>
     * enabled
     * </TD>
     * <TD>
     * x ms
     * </TD>
     * <TD>
     * n bytes
     * </TD>
     * <TD>
     * block for <I>x</I> ms or until min(<I>m</I>,<I>n</I>) bytes are available
     * </TD>
     * </TR>
     *
     * </TABLE>
     * <p>
     * Note, however, that framing errors may cause the Timeout and
     * Threshold values to complete prematurely without raising an exception.
     * <p>
     * Enabling the Timeout OR Threshold with a value a zero is a special case.
     * This causes the underlying driver to poll for incoming data instead
     * being event driven. Otherwise, the behaviour is identical to having
     * both the Timeout and Threshold disabled.
     *
     * @return InputStream object that can be used to read from the port
     * @throws java.io.IOException if an I/O error occurred
     */
    public abstract InputStream getInputStream() throws IOException;

    /**
     * Returns an output stream. This is the only way to send data
     * to the communications port. If the port is unidirectional
     * and doesn't support sending data, then getOutputStream
     * returns null.
     *
     * @return OutputStream object that can be used to write to the port
     * @throws java.io.IOException if an I/O error occurred
     */
    public abstract OutputStream getOutputStream() throws IOException;

    /**
     * Closes the communications port.
     * The application must call close when it is done with the port.
     * Notification of this ownership change will be propagated to all classes
     * registered using addPortOwnershipListener.
     */
    public void close() {
        try {
            CommPortIdentifier.getPortIdentifier(this).internalClosePort();
        } catch (NoSuchPortException ignore) {
        }
    }

    /**
     * Enables receive threshold, if this feature is supported by the driver.
     * When the receive threshold condition becomes true, a read
     * from the input stream for this port will return immediately.
     * <p>
     * enableReceiveThreshold is an advisory method which the driver
     * may not implement. By default, receive threshold is not enabled.
     * <p>
     * An application can determine whether the driver supports this feature
     * by first calling the enableReceiveThreshold method and then
     * calling the isReceiveThresholdEnabled method. If
     * isReceiveThresholdEnabled still returns false, then receive
     * threshold is not supported by the driver. If the driver does not implement
     * this feature, it will return from blocking reads at an appropriate time.
     * <p>
     * See getInputStream for description of exact behaviour.
     *
     * @param thresh when this many bytes are in the input buffer, return
     *               immediately from read.
     *               <p>
     *               </P>
     * @throws javax.comm.UnsupportedCommOperationException is thrown if receive
     *                                                      threshold is not supported by the underlying driver.
     */
    public abstract void enableReceiveThreshold(int thresh) throws UnsupportedCommOperationException;

    /**
     * Disables receive threshold.
     */
    public abstract void disableReceiveThreshold();

    /**
     * Checks if receive threshold is enabled.
     *
     * @return boolean true if the driver supports receive threshold.
     * @since CommAPI 1.1
     */
    public abstract boolean isReceiveThresholdEnabled();

    /**
     * Gets the integer value of the receive threshold. If the receive threshold
     * is disabled or not supported by the driver, then the value returned
     * is meaningless.
     *
     * @return number of bytes for receive threshold
     */
    public abstract int getReceiveThreshold();

    /**
     * Enables receive timeout, if this feature is supported by the driver.
     * When the receive timeout condition becomes true, a read
     * from the input stream for this port will return immediately.
     * <p>
     * enableReceiveTimeout is an advisory method which the driver
     * may not implement. By default, receive timeout is not enabled.
     * <p>
     * An application can determine whether the driver supports this feature
     * by first calling the enableReceiveTimeout method and then
     * calling the isReceiveTimeout method. If
     * isReceiveTimeout still returns false, then receive timeout
     * is not supported by the driver.
     * <p>
     * See getInputStream for description of exact behaviour.
     *
     * @param rcvTimeout when this many milliseconds have elapsed, return
     *                   immediately from read, regardless of bytes in
     *                   input buffer.
     *                   <p>
     *                   </P>
     * @throws javax.comm.UnsupportedCommOperationException is thrown if receive
     *                                                      timeout is not supported by the underlying driver.
     */
    public abstract void enableReceiveTimeout(int rcvTimeout) throws UnsupportedCommOperationException;

    /**
     * Disables receive timeout.
     */
    public abstract void disableReceiveTimeout();

    /**
     * Checks if receive timeout is enabled.
     *
     * @return boolean true if the driver supports receive timeout.
     */
    public abstract boolean isReceiveTimeoutEnabled();

    /**
     * Gets the integer value of the receive timeout. If the receive timeout
     * is disabled or not supported by the driver, then the value returned
     * is meaningless.
     *
     * @return number of milliseconds in receive timeout
     */
    public abstract int getReceiveTimeout();

    /**
     * Enables receive framing, if this feature is supported by the driver.
     * When the receive framing condition becomes true, a read
     * from the input stream for this port will return immediately.
     * <p>
     * enableReceiveFraming is an advisory method which the driver
     * may not implement. By default, receive framing is not enabled.
     * <p>
     * An application can determine whether the driver supports this feature
     * by first calling the enableReceiveFraming method and then
     * calling the isReceiveFramingEnabled method. If
     * isReceiveFramingEnabled still returns false, then receive
     * framing is not supported by the driver.
     * <p>
     * Note: As implemented in this method, framing is not related to
     * bit-level framing at the hardware level, and is not
     * associated with data errors.
     *
     * @param framingByte this byte in the input stream
     *                    suggests the end of the received frame. Blocked reads
     *                    will return immediately. Only the low 8 bits of framingByte
     *                    are used while the upper 24 bits are masked off. A value outside the range
     *                    of 0-255 will be converted to the value of its lowest 8 bits.
     *                    <p>
     *                    </P>
     * @throws javax.comm.UnsupportedCommOperationException is thrown if receive
     *                                                      timeout is not supported by the underlying driver.
     */
    public abstract void enableReceiveFraming(int framingByte) throws UnsupportedCommOperationException;

    /**
     * Disables receive framing.
     */
    public abstract void disableReceiveFraming();

    /**
     * Checks if receive framing is enabled.
     *
     * @return boolean true if the driver supports receive framing.
     */
    public abstract boolean isReceiveFramingEnabled();

    /**
     * Gets the current byte used for receive framing. If the receive framing
     * is disabled or not supported by the driver, then the value returned
     * is meaningless. The return value of getReceiveFramingByte
     * is an integer, the low 8 bits of which represent the current byte
     * used for receive framing.
     * <p>
     * Note: As implemented in this method, framing is not related to
     * bit-level framing at the hardware level, and is not
     * associated with data errors.
     *
     * @return integer current byte used for receive framing
     */
    public abstract int getReceiveFramingByte();

    /**
     * Sets the input buffer size.
     * Note that this is advisory and memory availability may
     * determine the ultimate buffer size used by the driver.
     *
     * @param size size of the input buffer
     */
    public abstract void setInputBufferSize(int size);

    /**
     * Gets the input buffer size.
     * Note that this method is advisory and the underlying OS may choose
     * not to report correct values for the buffer size.
     *
     * @return input buffer size currently in use
     */
    public abstract int getInputBufferSize();

    /**
     * Sets the output buffer size.
     * Note that this is advisory and memory availability may
     * determine the ultimate buffer size used by the driver.
     *
     * @param size size of the output buffer
     */
    public abstract void setOutputBufferSize(int size);

    /**
     * Gets the output buffer size.
     * Note that this method is advisory and the underlying OS may choose
     * not to report correct values for the buffer size.
     *
     * @return output buffer size currently in use
     */
    public abstract int getOutputBufferSize();
}
