/*
 * Copyright (c) 2025 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.comm.jserialcomm;

import java.io.FileDescriptor;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.TooManyListenersException;
import javax.comm.PortInUseException;
import javax.comm.SerialPort;
import javax.comm.SerialPortEventListener;
import javax.comm.UnsupportedCommOperationException;

import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;

import static java.lang.System.getLogger;


/**
 * JSerialCommSerialPort.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2025-09-09 nsano initial version <br>
 */
public class JSerialCommSerialPort extends SerialPort {

    private static final Logger logger = getLogger(JSerialCommSerialPort.class.getName());

    private final com.fazecast.jSerialComm.SerialPort serialPort;

    // javax.comm does not define these constants, so we define them here.
    private static final int NOTIFY_ON_DATA_AVAILABLE = 1;
    private static final int NOTIFY_ON_OUTPUT_EMPTY = 1 << 1;
    private static final int NOTIFY_ON_CTS = 1 << 2;
    private static final int NOTIFY_ON_DSR = 1 << 3;
    private static final int NOTIFY_ON_RING_INDICATOR = 1 << 4;
    private static final int NOTIFY_ON_CARRIER_DETECT = 1 << 5;
    private static final int NOTIFY_ON_OVERRUN_ERROR = 1 << 6;
    private static final int NOTIFY_ON_PARITY_ERROR = 1 << 7;
    private static final int NOTIFY_ON_FRAMING_ERROR = 1 << 8;
    private static final int NOTIFY_ON_BREAK_INTERRUPT = 1 << 9;

    /**
     * A helper class to build {@link javax.comm.SerialPortEvent} objects.
     * This mimics the builder pattern for cleaner event creation.
     */
    private record SerialPortEventBuilder(JSerialCommSerialPort source) {

        /**
         * @param source the serial port that is the source of the event.
         */
        private SerialPortEventBuilder {
        }

        /**
         * @param eventType the type of the event, e.g., {@link javax.comm.SerialPortEvent#DATA_AVAILABLE}.
         */
        javax.comm.SerialPortEvent build(int eventType) {
logger.log(Level.DEBUG, "eventType: " + eventType);
            return new javax.comm.SerialPortEvent(source, eventType, !source.isCD(), source.isCD());
        }
    }

    private class WrappedSerialPortDataListener implements SerialPortDataListener {
        private final SerialPortEventListener eventListener;
        private int javaxMask;
        private int jscMask;

        WrappedSerialPortDataListener(SerialPortEventListener eventListener) {
            this.eventListener = eventListener;
            this.javaxMask = 0;
            this.jscMask = 0;
        }

        // isn't lazy?
        @Override
        public int getListeningEvents() {
//logger.log(Level.DEBUG, "getListeningEvents: %02x".formatted(jscMask));
//            return jscMask;
            return com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
        }

        int getJavaxMask() {
            return javaxMask;
        }

        void setMasks(int javaxMask, int jscMask) {
            this.javaxMask = javaxMask;
            this.jscMask = jscMask;
        }

        @Override
        public void serialEvent(SerialPortEvent serialPortEvent) {
logger.log(Level.DEBUG, "serialPortEvent: " + serialPortEvent);
            int eventType = serialPortEvent.getEventType();
            SerialPortEventBuilder builder = new SerialPortEventBuilder(JSerialCommSerialPort.this);
            if ((eventType & com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_DATA_AVAILABLE) != 0 && (javaxMask & NOTIFY_ON_DATA_AVAILABLE) != 0) {
                eventListener.serialEvent(builder.build(javax.comm.SerialPortEvent.DATA_AVAILABLE));
            }
            if ((eventType & com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_CTS) != 0 && (javaxMask & NOTIFY_ON_CTS) != 0) {
                eventListener.serialEvent(builder.build(javax.comm.SerialPortEvent.CTS));
            }
            if ((eventType & com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_DSR) != 0 && (javaxMask & NOTIFY_ON_DSR) != 0) {
                eventListener.serialEvent(builder.build(javax.comm.SerialPortEvent.DSR));
            }
            if ((eventType & com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_RING_INDICATOR) != 0 && (javaxMask & NOTIFY_ON_RING_INDICATOR) != 0) {
                eventListener.serialEvent(builder.build(javax.comm.SerialPortEvent.RI));
            }
            if ((eventType & com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_CARRIER_DETECT) != 0 && (javaxMask & NOTIFY_ON_CARRIER_DETECT) != 0) {
                eventListener.serialEvent(builder.build(javax.comm.SerialPortEvent.CD));
            }
            if ((eventType & com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_BREAK_INTERRUPT) != 0 && (javaxMask & NOTIFY_ON_BREAK_INTERRUPT) != 0) {
                eventListener.serialEvent(builder.build(javax.comm.SerialPortEvent.BI));
            }
        }
    }

    private WrappedSerialPortDataListener dataListener;

    @Override
    public synchronized void addEventListener(SerialPortEventListener eventListener) throws TooManyListenersException {
        if (this.dataListener != null) {
            throw new TooManyListenersException(this.name);
        }
        this.dataListener = new WrappedSerialPortDataListener(eventListener);
        serialPort.addDataListener(dataListener);
logger.log(Level.DEBUG, "dataListener: " + dataListener + ", jsc: %02x, java: %02x".formatted(dataListener.jscMask, dataListener.javaxMask));
    }

    @Override
    public synchronized int getBaudRate() {
        return serialPort.getBaudRate();
    }

    @Override
    public synchronized int getDataBits() {
        return serialPort.getNumDataBits();
    }

    @Override
    public synchronized int getFlowControlMode() {
        return serialPort.getFlowControlSettings();
    }

    @Override
    public synchronized int getParity() {
        return serialPort.getParity();
    }

    @Override
    public synchronized int getStopBits() {
        return serialPort.getNumStopBits();
    }

    // used by xeij
    public synchronized String getSystemPortName() {
        return serialPort.getSystemPortName();
    }

    // used by xeij
    public synchronized String getPortDescription() {
        return serialPort.getPortDescription();
    }

    // used by xeij
    public synchronized int getVendorID() {
        return serialPort.getVendorID();
    }

    // used by xeij
    public synchronized int getProductID() {
        return serialPort.getProductID();
    }

    // used by xeij
    public synchronized int bytesAvailable() {
        return serialPort.bytesAvailable();
    }

    // used by xeij
    public synchronized int readBytes(byte[] buffer, int bytesToRead) {
        return serialPort.readBytes(buffer, bytesToRead);
    }

    // used by xeij
    public synchronized void flushIOBuffers() {
        serialPort.flushIOBuffers();
    }

    // used by xeij
    public synchronized int writeBytes(byte[] buffer, int bytesToWrite) {
        return serialPort.writeBytes(buffer, bytesToWrite);
    }

    @Override
    public synchronized boolean isCD() {
        return serialPort.getDCD();
    }

    @Override
    public synchronized boolean isCTS() {
        return serialPort.getCTS();
    }

    @Override
    public synchronized boolean isDSR() {
        return serialPort.getDSR();
    }

    @Override
    public synchronized boolean isDTR() {
        return serialPort.getDTR();
    }

    @Override
    public synchronized boolean isRI() {
        return serialPort.getRI();
    }

    @Override
    public synchronized boolean isRTS() {
        return serialPort.getRTS();
    }

    @Override
    public synchronized void notifyOnBreakInterrupt(boolean x) {
        updateListener(x, NOTIFY_ON_BREAK_INTERRUPT, com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_BREAK_INTERRUPT);
    }

    @Override
    public synchronized void notifyOnCTS(boolean x) {
        updateListener(x, NOTIFY_ON_CTS, com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_CTS);
    }

    @Override
    public synchronized void notifyOnCarrierDetect(boolean x) {
        updateListener(x, NOTIFY_ON_CARRIER_DETECT, com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_CARRIER_DETECT);
    }

    @Override
    public synchronized void notifyOnDSR(boolean x) {
        updateListener(x, NOTIFY_ON_DSR, com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_DSR);
    }

    @Override
    public synchronized void notifyOnDataAvailable(boolean x) {
        updateListener(x, NOTIFY_ON_DATA_AVAILABLE, com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_DATA_AVAILABLE);
    }

    @Override
    public synchronized void notifyOnFramingError(boolean x) {
        // jSerialComm does not support this event type
    }

    @Override
    public synchronized void notifyOnOutputEmpty(boolean x) {
        // jSerialComm does not support this event type
    }

    @Override
    public synchronized void notifyOnOverrunError(boolean x) {
        // jSerialComm does not support this event type
    }

    @Override
    public synchronized void notifyOnParityError(boolean x) {
        // jSerialComm does not support this event type
    }

    @Override
    public synchronized void notifyOnRingIndicator(boolean x) {
        updateListener(x, NOTIFY_ON_RING_INDICATOR, com.fazecast.jSerialComm.SerialPort.LISTENING_EVENT_RING_INDICATOR);
    }

    // TODO does this work, after #addListener() is called?
    private void updateListener(boolean enable, int javaxMask, int jscMask) {
        if (dataListener == null) {
            return;
        }

        int currentJscMask = dataListener.getListeningEvents();
        int newJscMask;
        int newJavaxMask = dataListener.getJavaxMask();

        if (enable) {
            newJscMask = currentJscMask | jscMask;
            newJavaxMask |= javaxMask;
        } else {
            newJscMask = currentJscMask & ~jscMask;
            newJavaxMask &= ~javaxMask;
        }

        dataListener.setMasks(newJavaxMask, newJscMask);
logger.log(Level.DEBUG, "dataListener: " + dataListener + ", jsc: %02x, java: %02x".formatted(dataListener.jscMask, dataListener.javaxMask));
    }

    @Override
    public synchronized void removeEventListener() {
        this.dataListener = null;
        serialPort.removeDataListener();
    }

    @Override
    public synchronized void sendBreak(int duration) {
        serialPort.setBreak();
    }

    @Override
    public synchronized void setDTR(boolean x) {
        if (x) serialPort.setDTR();
        else serialPort.clearDTR();
    }

    @Override
    public synchronized void setRTS(boolean x) {
        if (x) serialPort.setRTS();
        else serialPort.clearRTS();
    }

    @Override
    public synchronized void disableReceiveFraming() {
        // Not supported
    }

    @Override
    public synchronized void disableReceiveThreshold() {
        // Not supported
    }

    @Override
    public synchronized void disableReceiveTimeout() {
        serialPort.setComPortTimeouts(com.fazecast.jSerialComm.SerialPort.TIMEOUT_READ_BLOCKING, 0, 0);
    }

    @Override
    public synchronized void enableReceiveThreshold(int value) throws UnsupportedCommOperationException {
    }

    @Override
    public synchronized void enableReceiveTimeout(int value) throws UnsupportedCommOperationException {
        serialPort.setComPortTimeouts(com.fazecast.jSerialComm.SerialPort.TIMEOUT_READ_BLOCKING, value, value);
    }

    @Override
    public synchronized void enableReceiveFraming(int framingByte) throws UnsupportedCommOperationException {
        throw new UnsupportedCommOperationException("receive framing not supported/implemented");
    }

    @Override
    public synchronized int getInputBufferSize() {
        return serialPort.getDeviceReadBufferSize();
    }

    @Override
    public synchronized int getOutputBufferSize() {
        return serialPort.getDeviceWriteBufferSize();
    }

    @Override
    public synchronized void setFlowControlMode(int mode) throws UnsupportedCommOperationException {
        serialPort.setFlowControl(mode);
    }

    // used by xeij
    public synchronized void setTimeouts(int newTimeoutMode, int newReadTimeout, int newWriteTimeout) throws UnsupportedCommOperationException {
        serialPort.setComPortTimeouts(newTimeoutMode, newReadTimeout, newWriteTimeout);
    }

    public synchronized void setSerialPortParams(int baudRate, int dataBits, int stopBits, int parity, boolean useRS485Mode) throws UnsupportedCommOperationException {
        serialPort.setComPortParameters(baudRate, dataBits, stopBits, parity, useRS485Mode);
    }

    @Override
    public synchronized void setSerialPortParams(int baudRate, int dataBits, int stopBits, int parity) throws UnsupportedCommOperationException {
        serialPort.setComPortParameters(baudRate, dataBits, stopBits, parity);
    }

    @Override
    public synchronized OutputStream getOutputStream() throws IOException {
        return serialPort.getOutputStream();
    }

    @Override
    public synchronized InputStream getInputStream() throws IOException {
        return serialPort.getInputStream();
    }

    @Override
    public synchronized int getReceiveFramingByte() {
        // Not supported
        return 0;
    }

    @Override
    public synchronized int getReceiveThreshold() {
        // Not supported
        return 0;
    }

    @Override
    public synchronized int getReceiveTimeout() {
        return serialPort.getReadTimeout() == 0 ? 0 : serialPort.getReadTimeout();
    }

    @Override
    public synchronized boolean isReceiveFramingEnabled() {
        // Not supported
        return false;
    }

    @Override
    public synchronized boolean isReceiveThresholdEnabled() {
        // Not supported
        return false;
    }

    @Override
    public synchronized boolean isReceiveTimeoutEnabled() {
        return serialPort.getReadTimeout() > 0;
    }

    @Override
    public synchronized void setInputBufferSize(int size) {
        // Not supported
    }

    @Override
    public synchronized void setOutputBufferSize(int size) {
        // Not supported
    }

    @Override
    public synchronized void close() {
        if (dataListener != null) {
            removeEventListener();
        }
        serialPort.closePort();
    }

    JSerialCommSerialPort(String name) throws PortInUseException {
        serialPort = com.fazecast.jSerialComm.SerialPort.getCommPort(name);
        serialPort.openPort();
        this.name = name;
logger.log(Level.DEBUG, "new serial port: %s".formatted(name));
    }

    JSerialCommSerialPort(FileDescriptor fd) throws PortInUseException {
        throw new UnsupportedOperationException("not supported the constructor with fd");
    }
}
