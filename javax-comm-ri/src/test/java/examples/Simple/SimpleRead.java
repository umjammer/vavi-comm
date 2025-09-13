package examples.Simple;

import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.TooManyListenersException;
import javax.comm.CommPortIdentifier;
import javax.comm.PortInUseException;
import javax.comm.SerialPort;
import javax.comm.SerialPortEvent;
import javax.comm.SerialPortEventListener;
import javax.comm.UnsupportedCommOperationException;

import static javax.comm.CommPortIdentifier.PORT_SERIAL;


public class SimpleRead implements Runnable, SerialPortEventListener {

    static CommPortIdentifier portId;
    static Enumeration<CommPortIdentifier> portList;
    InputStream inputStream;
    SerialPort serialPort;
    final Thread readThread;

    public static void main(String[] args) {
        boolean found = false;
        String port = "/dev/term/a";
        if (args.length > 0) {
            port = args[0];
        }

        portList = CommPortIdentifier.getPortIdentifiers();

        while (portList.hasMoreElements()) {
            portId = portList.nextElement();
            if (portId.getPortType() == PORT_SERIAL && portId.getName().equals(port)) {
                System.out.println("Found port: " + port);
                found = true;
                new SimpleRead();
            }
        }

        if (!found) {
            System.out.println("port " + port + " not found.");
        }
    }

    public SimpleRead() {
        try {
            this.serialPort = (SerialPort) portId.open("SimpleReadApp", 2000);
        } catch (PortInUseException ignored) {
        }

        try {
            this.inputStream = this.serialPort.getInputStream();
        } catch (IOException ignored) {
        }

        try {
            this.serialPort.addEventListener(this);
        } catch (TooManyListenersException ignored) {
        }

        this.serialPort.notifyOnDataAvailable(true);

        try {
            this.serialPort.setSerialPortParams(9600, 8, 1, 0);
        } catch (UnsupportedCommOperationException ignored) {
        }

        this.readThread = new Thread(this);
        this.readThread.start();
    }

    @Override
    public void run() {
        try {
            Thread.sleep(20000L);
        } catch (InterruptedException ignored) {
        }

    }

    @Override
    public void serialEvent(SerialPortEvent event) {
        switch (event.getEventType()) {
            case 1:
                byte[] buf = new byte[20];

                try {
                    while (this.inputStream.available() > 0) {
                        this.inputStream.read(buf);
                    }

                    System.out.print(new String(buf));
                } catch (IOException ignored) {
                }
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            default:
        }
    }
}
