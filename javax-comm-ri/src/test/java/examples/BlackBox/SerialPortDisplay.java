package examples.BlackBox;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.TooManyListenersException;
import javax.comm.CommPortIdentifier;
import javax.comm.CommPortOwnershipListener;
import javax.comm.PortInUseException;
import javax.comm.SerialPort;
import javax.comm.SerialPortEvent;
import javax.comm.SerialPortEventListener;

import static java.lang.System.getLogger;


public class SerialPortDisplay extends Panel implements SerialPortEventListener, MouseListener, CommPortOwnershipListener {

    private static final Logger logger = getLogger(SerialPortDisplay.class.getName());

    protected final CommPortIdentifier portID;
    public SerialPort port = null;
    protected InputStream in;
    protected OutputStream out;
    protected OutputStream outSave;
    protected boolean lineMonitor;
    protected final boolean silentReceive;
    protected final boolean modemMode;
    protected boolean open = false;
    protected int numDataBits = 1;
    private final int rcvDelay;
    private Thread rcvThread = null;
    private final BlackBox owner;
    private final boolean threadRcv;
    private final boolean friendly;
    private boolean waiting = false;
    Panel display;
    Panel statePanel;
    Panel textPanel;
    Label portName = null;
    BaudRate baudRate;
    DataBits dataBits;
    Parity parity;
    StopBits stopBits;
    CtlSigDisplay ctlSigs;
    FlowCtlDisplay flowCtl;
    Receiver receiver;
    Transmitter transmitter;

    public SerialPortDisplay(CommPortIdentifier portID, boolean threadRcv, boolean friendly, boolean silentReceive, boolean modemMode, int rcvDelay, BlackBox owner) throws PortInUseException {
        this.setLayout(new BorderLayout());
        this.owner = owner;
        this.lineMonitor = false;
        this.outSave = null;
        this.portID = portID;
        this.threadRcv = threadRcv;
        this.friendly = friendly;
        this.rcvDelay = rcvDelay;
        this.silentReceive = silentReceive;
        this.modemMode = modemMode;
        this.openBBPort();
    }

    private boolean openBBPort() throws PortInUseException {
        if (this.open) {
            this.closeBBPort();
        }

        this.portID.addPortOwnershipListener(this);

        try {
            this.port = (SerialPort) this.portID.open("BlackBox", 2000);
            if (this.port == null) {
                System.out.println("Error opening port " + this.portID.getName());
                return false;
            }

            this.open = true;
            this.waiting = false;
            if (this.portName != null) {
                this.portName.setForeground(Color.green);
            }

            try {
                this.in = this.port.getInputStream();
            } catch (IOException e) {
                System.out.println("Cannot open input stream");
            }

            try {
                if (this.modemMode) {
                    this.out = new ConvertedOutputStream(this.port.getOutputStream());
                } else {
                    this.out = this.port.getOutputStream();
                }
            } catch (IOException e) {
                System.out.println("Cannot open output stream");
            }

            this.createPanel();
            this.showValues();

            try {
                this.port.addEventListener(this);
            } catch (TooManyListenersException e) {
                logger.log(Level.ERROR, e.getMessage(), e);
            }

            this.port.notifyOnCTS(true);
            this.port.notifyOnDSR(true);
            this.port.notifyOnRingIndicator(true);
            this.port.notifyOnCarrierDetect(true);
            this.port.notifyOnOverrunError(true);
            this.port.notifyOnParityError(true);
            this.port.notifyOnFramingError(true);
            this.port.notifyOnBreakInterrupt(true);
            this.port.notifyOnDataAvailable(true);
            this.port.notifyOnOutputEmpty(true);
            if (this.threadRcv && this.rcvThread == null) {
                this.rcvThread = new Thread(this.receiver, "Rcv " + this.port.getName());
                this.rcvThread.start();
            } else {
                this.rcvThread = null;
            }
        } catch (PortInUseException e) {
            System.out.println("Queueing open for " + this.portID.getName() + ": port in use by " + e.currentOwner);
            if (this.portName != null) {
                this.portName.setForeground(Color.yellow);
            }

            this.waiting = true;
        }

        return true;
    }

    public void closeBBPort() {
        if (this.open) {
            System.out.println("Closing " + this.port.getName());
            this.portName.setForeground(Color.red);
            this.open = false;
            this.transmitter.stopTransmit();
            if (this.rcvThread != null) {
                this.rcvThread.interrupt();
                this.rcvThread = null;
            }

            this.port.removeEventListener();
            this.portID.removePortOwnershipListener(this);
            this.port.close();
            this.port = null;
            this.ctlSigs.setPort(this.port);
            this.flowCtl.setPort(this.port);
            this.receiver.setPort(this.port);
            this.transmitter.setPort(this.port);
            this.transmitter.clearValues();
            this.receiver.clearValues();
            this.flowCtl.clearValues();
            this.ctlSigs.clearValues();
            this.ctlSigs.clearErrorValues();
            this.showValues();
        }

    }

    public SerialPort getPort() {
        return this.open ? this.port : null;
    }

    private OutputStream getOutputStream() {
        return this.out;
    }

    private void setOutputStream(OutputStream out) {
        this.outSave = this.getOutputStream();
        this.out = out;
    }

    public void setLineMonitor(SerialPortDisplay display, boolean lineMonitor) {
        this.lineMonitor = lineMonitor;
        display.lineMonitor = lineMonitor;
        if (this.lineMonitor) {
            this.setOutputStream(display.getOutputStream());
            display.setOutputStream(this.outSave);
        } else {
            display.setOutputStream(this.getOutputStream());
            this.setOutputStream(this.outSave);
        }

    }

    private void createPanel() {
        if (this.portName != null) {
            this.ctlSigs.setPort(this.port);
            this.flowCtl.setPort(this.port);
            this.receiver.setPort(this.port);
            this.transmitter.setPort(this.port);
        } else {
            this.display = new Panel();
            this.display.setLayout(new FlowLayout());
            this.portName = new Label(this.portID.getName());
            if (this.open) {
                this.portName.setForeground(Color.green);
            } else if (this.waiting) {
                this.portName.setForeground(Color.yellow);
            } else {
                this.portName.setForeground(Color.red);
            }

            this.portName.addMouseListener(this);
            this.display.add(this.portName);
            this.baudRate = new BaudRate(this);
            this.display.add(this.baudRate);
            this.dataBits = new DataBits(this);
            this.display.add(this.dataBits);
            this.stopBits = new StopBits(this);
            this.display.add(this.stopBits);
            this.parity = new Parity(this);
            this.display.add(this.parity);
            this.add("North", this.display);
            this.statePanel = new Panel();
            this.statePanel.setLayout(new BorderLayout());
            this.ctlSigs = new CtlSigDisplay(this.port);
            this.statePanel.add("North", this.ctlSigs);
            this.flowCtl = new FlowCtlDisplay(this.port);
            this.statePanel.add("South", this.flowCtl);
            this.add("South", this.statePanel);
            this.textPanel = new Panel();
            this.textPanel.setLayout(new BorderLayout());
            this.receiver = new Receiver(this, 6, 40, this.rcvDelay /* , this.silentReceive */);
            this.textPanel.add("East", this.receiver);
            this.transmitter = new Transmitter(this, 6, 40 /* , this.modemMode */);
            this.textPanel.add("West", this.transmitter);
            this.add("Center", this.textPanel);
            this.owner.addPanel(this);
        }

    }

    protected void showValues() {
        this.baudRate.showValue();
        this.dataBits.showValue();
        this.stopBits.showValue();
        this.parity.showValue();
        this.transmitter.setBitsPerCharacter(this.numDataBits);
        this.receiver.setBitsPerCharacter(this.numDataBits);
        this.transmitter.showValues();
        this.receiver.showValues();
        this.flowCtl.showValues();
        this.ctlSigs.showValues();
        this.ctlSigs.showErrorValues();
    }

    @Override
    public void serialEvent(SerialPortEvent event) {
        if (this.port == null) {
            System.out.println(this.port.getName() + "got serial event on a closed port");
        } else {
            switch (event.getEventType()) {
                case 1:
                    this.ctlSigs.DA = true;
                    this.ctlSigs.showErrorValues();
                    if (this.rcvThread != null) {
                        synchronized (this.receiver) {
                            this.receiver.notify();
                        }
                    } else if (this.threadRcv) {
                        System.out.println(this.port.getName() + "Receive thread has died!");
                        this.rcvThread = new Thread(this.receiver, "Rcv " + this.port.getName());
                        this.rcvThread.start();
                    } else {
                        this.receiver.readData();
                    }
                    break;
                case 2:
                    this.ctlSigs.BE = true;
                    this.ctlSigs.showErrorValues();
                    break;
                case 3:
                case 4:
                case 5:
                case 6:
                    this.ctlSigs.showValues();
                    break;
                case 7:
                    this.ctlSigs.OELabel.setState(event.getNewValue());
                    break;
                case 8:
                    this.ctlSigs.PELabel.setState(event.getNewValue());
                    break;
                case 9:
                    this.ctlSigs.FELabel.setState(event.getNewValue());
                    break;
                case 10:
                    this.ctlSigs.BILabel.setState(event.getNewValue());
            }

        }
    }

    @Override
    public void mouseClicked(MouseEvent event) {
    }

    @Override
    public void mouseEntered(MouseEvent event) {
    }

    @Override
    public void mouseExited(MouseEvent event) {
    }

    @Override
    public void mousePressed(MouseEvent event) {
        if (this.open) {
            this.closeBBPort();
        } else {
            try {
                this.openBBPort();
            } catch (PortInUseException e) {
                System.out.println(this.portID.getName() + " is in use by " + e.currentOwner);
            }
        }

    }

    @Override
    public void mouseReleased(MouseEvent event) {
    }

    @Override
    public void ownershipChange(int ownership) {
        switch (ownership) {
            case 1:
                System.out.println(this.portID.getName() + ": PORT_OWNED [by this application]");
                break;
            case 2:
                System.out.println(this.portID.getName() + ": PORT_UNOWNED");
                if (this.waiting) {
                    try {
                        this.openBBPort();
                    } catch (PortInUseException e) {
                        System.out.println(this.portID.getName() + " s/b free but is in use by " + e.currentOwner);
                    }
                }
                break;
            case 3:
                System.out.println(this.portID.getName() + ": PORT_OWNERSHIP_REQUESTED [by this application]");
                if (this.friendly && this.open) {
                    this.closeBBPort();
                }
        }
    }
}
