package examples.SerialDemo;

import java.awt.TextArea;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.TooManyListenersException;
import javax.comm.CommPortIdentifier;
import javax.comm.CommPortOwnershipListener;
import javax.comm.NoSuchPortException;
import javax.comm.PortInUseException;
import javax.comm.SerialPort;
import javax.comm.SerialPortEvent;
import javax.comm.SerialPortEventListener;
import javax.comm.UnsupportedCommOperationException;

import static java.lang.System.getLogger;


public class SerialConnection implements SerialPortEventListener, CommPortOwnershipListener {

    private static final Logger logger = getLogger(SerialConnection.class.getName());

    private final SerialDemo parent;
    private final TextArea messageAreaOut;
    private final TextArea messageAreaIn;
    private final SerialParameters parameters;
    private OutputStream os;
    private InputStream is;
    private KeyHandler keyHandler;
    private CommPortIdentifier portId;
    private SerialPort sPort;
    private boolean open;

    public SerialConnection(SerialDemo parent, SerialParameters parameters, TextArea messageAreaOut, TextArea messageAreaIn) {
        this.parent = parent;
        this.parameters = parameters;
        this.messageAreaOut = messageAreaOut;
        this.messageAreaIn = messageAreaIn;
        this.open = false;
    }

    public void openConnection() throws SerialConnectionException {
        try {
            this.portId = CommPortIdentifier.getPortIdentifier(this.parameters.getPortName());
        } catch (NoSuchPortException e) {
            throw new SerialConnectionException(e.getMessage());
        }

        try {
            this.sPort = (SerialPort) this.portId.open("SerialDemo", 30000);
        } catch (PortInUseException e) {
            throw new SerialConnectionException(e.getMessage());
        }

        try {
            this.setConnectionParameters();
        } catch (SerialConnectionException e) {
            this.sPort.close();
            throw e;
        }

        try {
            this.os = this.sPort.getOutputStream();
            this.is = this.sPort.getInputStream();
        } catch (IOException e) {
            this.sPort.close();
            throw new SerialConnectionException("Error opening i/o streams");
        }

        this.keyHandler = new KeyHandler(this.os);
        this.messageAreaOut.addKeyListener(this.keyHandler);

        try {
            this.sPort.addEventListener(this);
        } catch (TooManyListenersException e) {
            this.sPort.close();
            throw new SerialConnectionException("too many listeners added");
        }

        this.sPort.notifyOnDataAvailable(true);
        this.sPort.notifyOnBreakInterrupt(true);

        try {
            this.sPort.enableReceiveTimeout(30);
        } catch (UnsupportedCommOperationException ignored) {
        }

        this.portId.addPortOwnershipListener(this);
        this.open = true;
    }

    public void setConnectionParameters() throws SerialConnectionException {
        int baudRate = this.sPort.getBaudRate();
        int dataBits = this.sPort.getDataBits();
        int stopBits = this.sPort.getStopBits();
        int parity = this.sPort.getParity();
        int flowControlMode = this.sPort.getFlowControlMode();

        try {
            this.sPort.setSerialPortParams(this.parameters.getBaudRate(), this.parameters.getDatabits(), this.parameters.getStopbits(), this.parameters.getParity());
        } catch (UnsupportedCommOperationException e) {
            this.parameters.setBaudRate(baudRate);
            this.parameters.setDatabits(dataBits);
            this.parameters.setStopbits(stopBits);
            this.parameters.setParity(parity);
            throw new SerialConnectionException("Unsupported parameter");
        }

        try {
            this.sPort.setFlowControlMode(this.parameters.getFlowControlIn() | this.parameters.getFlowControlOut());
        } catch (UnsupportedCommOperationException e) {
            throw new SerialConnectionException("Unsupported flow control");
        }
    }

    public void closeConnection() {
        if (this.open) {
            this.messageAreaOut.removeKeyListener(this.keyHandler);
            if (this.sPort != null) {
                try {
                    this.os.close();
                    this.is.close();
                } catch (IOException e) {
                    logger.log(Level.DEBUG, e.getMessage());
                }

                this.sPort.close();
                this.portId.removePortOwnershipListener(this);
            }

            this.open = false;
        }
    }

    public void sendBreak() {
        this.sPort.sendBreak(1000);
    }

    public boolean isOpen() {
        return this.open;
    }

    @Override
    public void serialEvent(SerialPortEvent event) {
        StringBuilder sb = new StringBuilder();
        int r = 0;
        switch (event.getEventType()) {
            case 1:
                while (true) {
                    if (r != -1) {
                        try {
                            r = this.is.read();
                            if (r != -1) {
                                if ('\r' == (char) r) {
                                    sb.append('\n');
                                } else {
                                    sb.append((char) r);
                                }
                                continue;
                            }
                        } catch (IOException e) {
                            logger.log(Level.DEBUG, e.getMessage());
                            return;
                        }
                    }

                    this.messageAreaIn.append(new String(sb));
                    return;
                }
            case 10:
                this.messageAreaIn.append("\n--- BREAK RECEIVED ---\n");
        }
    }

    @Override
    public void ownershipChange(int ownership) {
        if (ownership == 3) {
            new PortRequestedDialog(this.parent);
        }
    }

    static class KeyHandler extends KeyAdapter {

        final OutputStream os;

        public KeyHandler(OutputStream os) {
            this.os = os;
        }

        @Override
        public void keyTyped(KeyEvent event) {
            char keyChar = event.getKeyChar();

            try {
                this.os.write(keyChar);
            } catch (IOException e) {
                System.err.println("OutputStream write error: " + e);
            }
        }
    }
}
