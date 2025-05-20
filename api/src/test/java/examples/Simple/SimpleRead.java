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


public class SimpleRead implements Runnable, SerialPortEventListener {

    static CommPortIdentifier portId;
    static Enumeration<CommPortIdentifier> portList;
    InputStream inputStream;
    SerialPort serialPort;
    final Thread readThread;

    public static void main(String[] var0) {
        boolean var1 = false;
        String var2 = "/dev/term/a";
        if (var0.length > 0) {
            var2 = var0[0];
        }

        portList = CommPortIdentifier.getPortIdentifiers();

        while (portList.hasMoreElements()) {
            portId = portList.nextElement();
            if (portId.getPortType() == 1 && portId.getName().equals(var2)) {
                System.out.println("Found port: " + var2);
                var1 = true;
                new SimpleRead();
            }
        }

        if (!var1) {
            System.out.println("port " + var2 + " not found.");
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
                byte[] var2 = new byte[20];

                try {
                    while (this.inputStream.available() > 0) {
                        this.inputStream.read(var2);
                    }

                    System.out.print(new String(var2));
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
