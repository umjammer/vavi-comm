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

    public SerialConnection(SerialDemo var1, SerialParameters var2, TextArea var3, TextArea var4) {
        this.parent = var1;
        this.parameters = var2;
        this.messageAreaOut = var3;
        this.messageAreaIn = var4;
        this.open = false;
    }

    public void openConnection() throws SerialConnectionException {
        try {
            this.portId = CommPortIdentifier.getPortIdentifier(this.parameters.getPortName());
        } catch (NoSuchPortException var7) {
            throw new SerialConnectionException(var7.getMessage());
        }

        try {
            this.sPort = (SerialPort) this.portId.open("SerialDemo", 30000);
        } catch (PortInUseException var6) {
            throw new SerialConnectionException(var6.getMessage());
        }

        try {
            this.setConnectionParameters();
        } catch (SerialConnectionException var5) {
            this.sPort.close();
            throw var5;
        }

        try {
            this.os = this.sPort.getOutputStream();
            this.is = this.sPort.getInputStream();
        } catch (IOException var4) {
            this.sPort.close();
            throw new SerialConnectionException("Error opening i/o streams");
        }

        this.keyHandler = new KeyHandler(this.os);
        this.messageAreaOut.addKeyListener(this.keyHandler);

        try {
            this.sPort.addEventListener(this);
        } catch (TooManyListenersException var3) {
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
        int var1 = this.sPort.getBaudRate();
        int var2 = this.sPort.getDataBits();
        int var3 = this.sPort.getStopBits();
        int var4 = this.sPort.getParity();
        int var5 = this.sPort.getFlowControlMode();

        try {
            this.sPort.setSerialPortParams(this.parameters.getBaudRate(), this.parameters.getDatabits(), this.parameters.getStopbits(), this.parameters.getParity());
        } catch (UnsupportedCommOperationException var8) {
            this.parameters.setBaudRate(var1);
            this.parameters.setDatabits(var2);
            this.parameters.setStopbits(var3);
            this.parameters.setParity(var4);
            throw new SerialConnectionException("Unsupported parameter");
        }

        try {
            this.sPort.setFlowControlMode(this.parameters.getFlowControlIn() | this.parameters.getFlowControlOut());
        } catch (UnsupportedCommOperationException var7) {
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
        StringBuilder var2 = new StringBuilder();
        int var3 = 0;
        switch (event.getEventType()) {
            case 1:
                while (true) {
                    if (var3 != -1) {
                        try {
                            var3 = this.is.read();
                            if (var3 != -1) {
                                if ('\r' == (char) var3) {
                                    var2.append('\n');
                                } else {
                                    var2.append((char) var3);
                                }
                                continue;
                            }
                        } catch (IOException e) {
                            logger.log(Level.DEBUG, e.getMessage());
                            return;
                        }
                    }

                    this.messageAreaIn.append(new String(var2));
                    return;
                }
            case 10:
                this.messageAreaIn.append("\n--- BREAK RECEIVED ---\n");
        }

    }

    @Override
    public void ownershipChange(int var1) {
        if (var1 == 3) {
            new PortRequestedDialog(this.parent);
        }

    }

    static class KeyHandler extends KeyAdapter {

        final OutputStream os;

        public KeyHandler(OutputStream var2) {
            this.os = var2;
        }

        @Override
        public void keyTyped(KeyEvent var1) {
            char var2 = var1.getKeyChar();

            try {
                this.os.write(var2);
            } catch (IOException var4) {
                System.err.println("OutputStream write error: " + var4);
            }

        }
    }
}
