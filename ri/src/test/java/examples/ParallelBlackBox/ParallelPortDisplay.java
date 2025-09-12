package examples.ParallelBlackBox;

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
import javax.comm.ParallelPort;
import javax.comm.ParallelPortEvent;
import javax.comm.ParallelPortEventListener;
import javax.comm.PortInUseException;

import static java.lang.System.getLogger;
import static javax.comm.ParallelPortEvent.PAR_EV_BUFFER;
import static javax.comm.ParallelPortEvent.PAR_EV_ERROR;


public class ParallelPortDisplay extends Panel implements ParallelPortEventListener, MouseListener, CommPortOwnershipListener {

    private static final Logger logger = getLogger(ParallelPortDisplay.class.getName());

    protected final CommPortIdentifier portID;
    protected ParallelPort port = null;
    public InputStream in;
    public OutputStream out;
    protected OutputStream outSave;
    public boolean lineMonitor;
    public boolean open = false;
    private final int rcvDelay;
    private Thread rcvThread = null;
    private final ParallelBlackBox owner;
    private final boolean threadRcv;
    private final boolean friendly;
    private boolean waiting = false;
    Panel display;
    Panel textPanel;
    Label portName = null;
    LPTMode mode;
    public CtlSigDisplay ctlSigs;
    Receiver receiver;
    public Transmitter transmitter;

    public ParallelPortDisplay(CommPortIdentifier portID, boolean threadRcv, boolean friendly, int rcvDelay, ParallelBlackBox owner) throws PortInUseException {
        this.setLayout(new BorderLayout());
        this.owner = owner;
        this.lineMonitor = false;
        this.outSave = null;
        this.portID = portID;
        this.threadRcv = threadRcv;
        this.friendly = friendly;
        this.rcvDelay = rcvDelay;
        this.openPBBPort();
    }

    private boolean openPBBPort() throws PortInUseException {
        if (this.open) {
            this.closePBBPort();
        }

        this.portID.addPortOwnershipListener(this);

        try {
            this.port = (ParallelPort) this.portID.open("ParallelBlackBox", 2000);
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
                System.out.println(this.portID.getName() + ": Input stream unavailable - warning only.");
            }

            if (this.in != null) {
                System.out.println(this.portID.getName() + ": Opened input stream.");
            }

            try {
                this.out = this.port.getOutputStream();
            } catch (IOException e) {
                System.out.println("Fatal Error: Cannot open output stream");
                System.exit(-1);
            }

            if (this.out != null) {
                System.out.println(this.portID.getName() + ": Opened output stream.");
            }

            this.createPanel();
            this.showValues();

            try {
                this.port.addEventListener(this);
            } catch (TooManyListenersException e) {
                logger.log(Level.ERROR, e.getMessage(), e);
            }

            this.port.notifyOnBuffer(true);
            this.port.notifyOnError(true);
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

    public void closePBBPort() {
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
            this.receiver.setPort(this.port);
            this.transmitter.setPort(this.port);
            this.transmitter.clearValues();
            this.receiver.clearValues();
            this.ctlSigs.clearValues();
            this.ctlSigs.clearErrorValues();
            this.showValues();
        }
    }

    public ParallelPort getPort() {
        return this.open ? this.port : null;
    }

    private OutputStream getOutputStream() {
        return this.out;
    }

    private void setOutputStream(OutputStream out) {
        this.outSave = this.getOutputStream();
        this.out = out;
    }

    public void setLineMonitor(ParallelPortDisplay display, boolean lineMonitor) {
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
            this.mode = new LPTMode(this);
            this.display.add(this.mode);
            this.add("North", this.display);
            this.ctlSigs = new CtlSigDisplay(this.port);
            this.add("South", this.ctlSigs);
            this.textPanel = new Panel();
            this.textPanel.setLayout(new BorderLayout());
            this.receiver = new Receiver(this, 6, 40, this.rcvDelay);
            this.textPanel.add("East", this.receiver);
            this.transmitter = new Transmitter(this, 6, 40);
            this.textPanel.add("West", this.transmitter);
            this.add("Center", this.textPanel);
            this.owner.addPanel(this);
        }
    }

    protected void showValues() {
        this.mode.showValue();
        this.transmitter.showValues();
        this.receiver.showValues();
        this.ctlSigs.showValues();
        this.ctlSigs.showErrorValues();
    }

    @Override
    public void parallelEvent(ParallelPortEvent event) {
        if (this.port == null) {
            System.out.println(this.port.getName() + "got parallel event on a closed port");
        } else {
            switch (event.getEventType()) {
                case PAR_EV_ERROR:
                    this.ctlSigs.showErrorValues();
                    break;
                case PAR_EV_BUFFER:
                    this.ctlSigs.BE = true;
                    this.ctlSigs.showErrorValues();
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
            this.closePBBPort();
        } else {
            try {
                this.openPBBPort();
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
                        this.openPBBPort();
                    } catch (PortInUseException e) {
                        System.out.println(this.portID.getName() + " s/b free but is in use by " + e.currentOwner);
                    }
                }
                break;
            case 3:
                System.out.println(this.portID.getName() + ": PORT_OWNERSHIP_REQUESTED [by this application]");
                if (this.friendly && this.open) {
                    this.closePBBPort();
                }
        }
    }
}
