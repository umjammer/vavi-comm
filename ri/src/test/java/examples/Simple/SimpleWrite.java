package examples.Simple;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Enumeration;
import javax.comm.CommPortIdentifier;
import javax.comm.PortInUseException;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;

import static javax.comm.CommPortIdentifier.PORT_SERIAL;


public class SimpleWrite {

    static Enumeration<CommPortIdentifier> portList;
    static CommPortIdentifier portId;
    static final String messageString = "Hello, world!";
    static SerialPort serialPort;
    static OutputStream outputStream;
    static boolean outputBufferEmptyFlag = false;

    public static void main(String[] args) {
        boolean found = false;
        String port = "/dev/term/a";
        if (args.length > 0) {
            port = args[0];
        }

        portList = CommPortIdentifier.getPortIdentifiers();

        while (true) {
            do {
                do {
                    if (!portList.hasMoreElements()) {
                        if (!found) {
                            System.out.println("port " + port + " not found.");
                        }

                        return;
                    }

                    portId = portList.nextElement();
                } while (portId.getPortType() != PORT_SERIAL);
            } while (!portId.getName().equals(port));

            System.out.println("Found port " + port);
            found = true;

            try {
                serialPort = (SerialPort) portId.open("SimpleWrite", 2000);
            } catch (PortInUseException e) {
                System.out.println("Port in use.");
                continue;
            }

            try {
                outputStream = serialPort.getOutputStream();
            } catch (IOException ignored) {
            }

            try {
                serialPort.setSerialPortParams(9600, 8, 1, 0);
            } catch (UnsupportedCommOperationException ignored) {
            }

            try {
                serialPort.notifyOnOutputEmpty(true);
            } catch (Exception e) {
                System.out.println("Error setting event notification");
                System.out.println(e);
                System.exit(-1);
            }

            System.out.println("Writing \"" + messageString + "\" to " + serialPort.getName());

            try {
                outputStream.write(messageString.getBytes());
            } catch (IOException ignored) {
            }

            try {
                Thread.sleep(2000L);
            } catch (Exception ignored) {
            }

            serialPort.close();
            System.exit(1);
        }
    }
}
