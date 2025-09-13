package examples.ParallelBlackBox;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Insets;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.Enumeration;
import javax.comm.CommPortIdentifier;
import javax.comm.NoSuchPortException;
import javax.comm.ParallelPort;
import javax.comm.PortInUseException;

import static javax.comm.CommPortIdentifier.PORT_PARALLEL;


public class ParallelBlackBox extends Frame implements WindowListener {

    static int portNum = 0;
    static int panelNum = 0;
    static int rcvDelay = 0;
    static ParallelPortDisplay[] portDisp;
    static ParallelBlackBox win;
    static boolean threaded = true;
    static boolean friendly = false;

    public ParallelBlackBox() {
        super("Parallel Port Black Box Tester");
        this.addNotify();
        this.addWindowListener(this);
    }

    @Override
    public void windowIconified(WindowEvent event) {
    }

    @Override
    public void windowDeiconified(WindowEvent event) {
    }

    @Override
    public void windowOpened(WindowEvent event) {
    }

    @Override
    public void windowClosed(WindowEvent event) {
    }

    @Override
    public void windowActivated(WindowEvent event) {
    }

    @Override
    public void windowDeactivated(WindowEvent event) {
    }

    @Override
    public void windowClosing(WindowEvent event) {
        ParallelBlackBox.cleanup();
        this.dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        boolean open = true;
        boolean monitor = false;
        int i = 0;
        win = new ParallelBlackBox();
        win.setLayout(new FlowLayout());
        win.setBackground(Color.gray);

        CommPortIdentifier id;
label:
        for (portDisp = new ParallelPortDisplay[4]; args.length > i; ++i) {
            switch (args[i]) {
                case "-h" -> printUsage();
                case "-f" -> {
                    friendly = true;
                    System.out.println("Friendly mode");
                }
                case "-n" -> {
                    threaded = false;
                    System.out.println("No threads");
                }
                case "-l" -> {
                    monitor = true;
                    System.out.println("Line Monitor mode");
                }
                case "-d" -> {
                    ++i;
                    rcvDelay = Integer.parseInt(args[i]);
                    System.out.println("Receive delay = " + rcvDelay + " msecs");
                }
                default -> {
                    if (args[i].equals("-p")) {
                        ++i;

                        for (; args.length > i; ++i) {
                            try {
                                id = CommPortIdentifier.getPortIdentifier(args[i]);
                                System.out.println("Opening port " + id.getName());
                                ParallelBlackBox.addPort(id);
                            } catch (NoSuchPortException e) {
                                System.out.println("Port " + args[i] + " not found!");
                            }
                        }

                        open = false;
                        break label;
                    }

                    System.out.println("Unknown option " + args[i]);
                    printUsage();
                }
            }
        }

        if (open) {
            Enumeration<CommPortIdentifier> e = CommPortIdentifier.getPortIdentifiers();
            if (e == null) {
                System.out.println("No comm ports found!");
                return;
            }

            while (e.hasMoreElements()) {
                id = e.nextElement();
                ParallelBlackBox.addPort(id);
            }
        }

        if (portNum > 0) {
            if (monitor) {
                if (portNum >= 2) {
                    portDisp[0].setLineMonitor(portDisp[1], true);
                } else {
                    System.out.println("Need 2 ports for line monitor!");
                    System.exit(0);
                }
            }
        } else {
            System.out.println("No parallel ports found!");
            System.exit(0);
        }
    }

    private static void addPort(CommPortIdentifier portId) {
        if (portId.getPortType() == PORT_PARALLEL) {
            if (portId.isCurrentlyOwned()) {
                System.out.println("Detected " + portId.getName() + " in use by " + portId.getCurrentOwner());
            }

            try {
                portDisp[portNum] = new ParallelPortDisplay(portId, threaded, friendly, rcvDelay, win);
                ++portNum;
            } catch (PortInUseException e) {
                System.out.println(portId.getName() + " in use by " + e.currentOwner);
            }
        }
    }

    public void addPanel(ParallelPortDisplay display) {
        win.add(display);
        win.validate();
        Dimension size = display.getSize();
        Insets insets = win.getInsets();
        size.height = (panelNum + 1) * (size.height + insets.top + insets.bottom) + 10;
        size.width = size.width + insets.left + insets.right + 20;
        win.setSize(size);
        win.setVisible(true);
        ++panelNum;
    }

    static void printUsage() {
        System.out.println("Usage: ParallelBlackBox [-h] | [-f] [-l] [-n] [-d receive_delay] [-p ports]");
        System.out.println("Where:");
        System.out.println("\t-h\tthis usage message");
        System.out.println("\t-f\tfriendly - relinquish port if requested");
        System.out.println("\t-l\trun as a line monitor");
        System.out.println("\t-n\tdo not use receiver threads");
        System.out.println("\t-d\tsleep for receive_delay msecs after each read");
        System.out.println("\t-p\tlist of ports to open (separated by spaces)");
        System.exit(0);
    }

    private static void cleanup() {
        while (portNum > 0) {
            --portNum;
            --panelNum;
            ParallelPort port = portDisp[portNum].getPort();
            if (port != null) {
                System.out.println("Closing port " + portNum + " (" + port.getName() + ")");
                portDisp[portNum].closePBBPort();
            }
        }
    }
}
