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

    public void windowIconified(WindowEvent var1) {
    }

    public void windowDeiconified(WindowEvent var1) {
    }

    public void windowOpened(WindowEvent var1) {
    }

    public void windowClosed(WindowEvent var1) {
    }

    public void windowActivated(WindowEvent var1) {
    }

    public void windowDeactivated(WindowEvent var1) {
    }

    public void windowClosing(WindowEvent var1) {
        this.cleanup();
        this.dispose();
        System.exit(0);
    }

    public static void main(String[] var0) {
        boolean var3 = true;
        boolean var4 = false;
        int var5 = 0;
        win = new BlackBox();
        win.setLayout(new FlowLayout());
        win.setBackground(Color.gray);

        CommPortIdentifier var2;
        for (portDisp = new SerialPortDisplay[40]; var0.length > var5; ++var5) {
            if (var0[var5].equals("-h")) {
                printUsage();
            } else if (var0[var5].equals("-f")) {
                friendly = true;
                System.out.println("Friendly mode");
            } else if (var0[var5].equals("-n")) {
                threaded = false;
                System.out.println("No threads");
            } else if (var0[var5].equals("-l")) {
                var4 = true;
                System.out.println("Line Monitor mode");
            } else if (var0[var5].equals("-m")) {
                modemMode = true;
                System.out.println("Modem mode");
            } else if (var0[var5].equals("-s")) {
                silentReceive = true;
                System.out.println("Silent Reciever");
            } else if (var0[var5].equals("-d")) {
                ++var5;
                rcvDelay = new Integer(var0[var5]);
                System.out.println("Receive delay = " + rcvDelay + " msecs");
            } else {
                if (var0[var5].equals("-p")) {
                    ++var5;

                    for (; var0.length > var5; ++var5) {
                        try {
                            var2 = CommPortIdentifier.getPortIdentifier(var0[var5]);
                            System.out.println("Opening port " + var2.getName());
                            win.addPort(var2);
                        } catch (NoSuchPortException var7) {
                            System.out.println("Port " + var0[var5] + " not found!");
                        }
                    }

                    var3 = false;
                    break;
                }

                System.out.println("Unknown option " + var0[var5]);
                printUsage();
            }
        }

        if (var3) {
            Enumeration var1 = CommPortIdentifier.getPortIdentifiers();
            if (var1 == null) {
                System.out.println("No comm ports found!");
                return;
            }

            while (var1.hasMoreElements()) {
                var2 = (CommPortIdentifier) var1.nextElement();
                win.addPort(var2);
            }
        }

        if (portNum > 0) {
            if (var4) {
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

    private void addPort(CommPortIdentifier var1) {
        if (var1.getPortType() == 1) {
            if (var1.isCurrentlyOwned()) {
                System.out.println("Detected " + var1.getName() + " in use by " + var1.getCurrentOwner());
            }

            try {
                portDisp[portNum] = new SerialPortDisplay(var1, threaded, friendly, silentReceive, modemMode, rcvDelay, win);
                ++portNum;
            } catch (PortInUseException var3) {
                System.out.println(var1.getName() + " in use by " + var3.currentOwner);
            }
        }

    }

    public void addPanel(SerialPortDisplay var1) {
        win.add(var1);
        win.validate();
        Dimension var2 = var1.getSize();
        Insets var3 = win.getInsets();
        var2.height = (panelNum + 1) * (var2.height + var3.top + var3.bottom) + 10;
        var2.width = var2.width + var3.left + var3.right + 20;
        win.setSize(var2);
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

    private void cleanup() {
        while (portNum > 0) {
            --portNum;
            --panelNum;
            SerialPort var1 = portDisp[portNum].getPort();
            if (var1 != null) {
                System.out.println("Closing port " + portNum + " (" + var1.getName() + ")");
                portDisp[portNum].closeBBPort();
            }
        }

    }
}
