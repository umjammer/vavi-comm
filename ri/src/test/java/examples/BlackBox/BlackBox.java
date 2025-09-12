package examples.BlackBox;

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
import javax.comm.PortInUseException;
import javax.comm.SerialPort;

import static javax.comm.CommPortIdentifier.PORT_SERIAL;


public class BlackBox extends Frame implements WindowListener {

    static int portNum = 0;
    static int panelNum = 0;
    static int rcvDelay = 0;
    static SerialPortDisplay[] portDisp;
    static BlackBox win;
    static boolean threaded = true;
    static boolean silentReceive = false;
    static boolean modemMode = false;
    static boolean friendly = false;

    public BlackBox() {
        super("Serial Port Black Box Tester");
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
        BlackBox.cleanup();
        this.dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        boolean noPort = true;
        boolean lineMonitor = false;
        int i = 0;
        win = new BlackBox();
        win.setLayout(new FlowLayout());
        win.setBackground(Color.gray);

        CommPortIdentifier id;
label:
        for (portDisp = new SerialPortDisplay[40]; args.length > i; ++i) {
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
                    lineMonitor = true;
                    System.out.println("Line Monitor mode");
                }
                case "-m" -> {
                    modemMode = true;
                    System.out.println("Modem mode");
                }
                case "-s" -> {
                    silentReceive = true;
                    System.out.println("Silent Reciever");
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
                                BlackBox.addPort(id);
                            } catch (NoSuchPortException e) {
                                System.out.println("Port " + args[i] + " not found!");
                            }
                        }

                        noPort = false;
                        break label;
                    }

                    System.out.println("Unknown option " + args[i]);
                    printUsage();
                }
            }
        }

        if (noPort) {
            Enumeration<?> e = CommPortIdentifier.getPortIdentifiers();
            if (e == null) {
                System.out.println("No comm ports found!");
                return;
            }

            while (e.hasMoreElements()) {
                id = (CommPortIdentifier) e.nextElement();
                BlackBox.addPort(id);
            }
        }

        if (portNum > 0) {
            if (lineMonitor) {
                if (portNum >= 2) {
                    portDisp[0].setLineMonitor(portDisp[1], true);
                } else {
                    System.out.println("Need 2 ports for line monitor!");
                    System.exit(0);
                }
            }
        } else {
            System.out.println("No serial ports found!");
            System.exit(0);
        }
    }

    private static void addPort(CommPortIdentifier id) {
        if (id.getPortType() == PORT_SERIAL) {
            if (id.isCurrentlyOwned()) {
                System.out.println("Detected " + id.getName() + " in use by " + id.getCurrentOwner());
            }

            try {
                portDisp[portNum] = new SerialPortDisplay(id, threaded, friendly, silentReceive, modemMode, rcvDelay, win);
                ++portNum;
            } catch (PortInUseException e) {
                System.out.println(id.getName() + " in use by " + e.currentOwner);
            }
        }
    }

    public void addPanel(SerialPortDisplay display) {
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
        System.out.println("Usage: BlackBox [-h] | [-f] [-l] [-m] [-n] [-s] [-d receive_delay] [-p ports]");
        System.out.println("Where:");
        System.out.println("\t-h\tthis usage message");
        System.out.println("\t-f\tfriendly - relinquish port if requested");
        System.out.println("\t-l\trun as a line monitor");
        System.out.println("\t-m\tnewline is \\n\\r (modem mode)");
        System.out.println("\t-n\tdo not use receiver threads");
        System.out.println("\t-s\tdon't display received data");
        System.out.println("\t-d\tsleep for receive_delay msecs after each read");
        System.out.println("\t-p\tlist of ports to open (separated by spaces)");
        System.exit(0);
    }

    private static void cleanup() {
        while (portNum > 0) {
            --portNum;
            --panelNum;
            SerialPort port = portDisp[portNum].getPort();
            if (port != null) {
                System.out.println("Closing port " + portNum + " (" + port.getName() + ")");
                portDisp[portNum].closeBBPort();
            }
        }
    }
}
