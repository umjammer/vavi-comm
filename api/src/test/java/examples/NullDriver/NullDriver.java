package examples.NullDriver;

import java.io.IOException;
import javax.comm.CommDriver;
import javax.comm.CommPort;
import javax.comm.CommPortIdentifier;


public class NullDriver implements CommDriver {

    @Override
    public void initialize() {
        CommPortIdentifier.addPortName("SerialPort1", 1, this);
        CommPortIdentifier.addPortName("SerialPort2", 1, this);
    }

    @Override
    public CommPort getCommPort(String portName, int portType) {
        NullSerialPort nullSerialPort = null;

        try {
            switch (portType) {
                case 1:
                    nullSerialPort = new NullSerialPort(portName);
                case 2:
            }
        } catch (IOException ignored) {
        }

        return nullSerialPort;
    }
}
