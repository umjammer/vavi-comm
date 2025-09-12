package examples.NullDriver;

import java.io.FileDescriptor;
import java.io.IOException;
import java.util.Enumeration;
import javax.comm.CommDriver;
import javax.comm.CommPort;
import javax.comm.CommPortIdentifier;
import javax.comm.UnsupportedCommOperationException;

import static javax.comm.CommPortIdentifier.PORT_PARALLEL;
import static javax.comm.CommPortIdentifier.PORT_SERIAL;


public class NullDriver implements CommDriver {

    @Override
    public void initialize() {
        CommPortIdentifier.addPortName("SerialPort1", PORT_SERIAL, this);
        CommPortIdentifier.addPortName("SerialPort2", PORT_SERIAL, this);
    }

    @Override
    public CommPort getCommPort(String portName, int portType) {
        NullSerialPort nullSerialPort = null;

        try {
            switch (portType) {
                case PORT_SERIAL:
                    nullSerialPort = new NullSerialPort(portName);
                case PORT_PARALLEL:
            }
        } catch (IOException ignored) {
        }

        return nullSerialPort;
    }

    @Override
    public CommPort getCommPort(FileDescriptor fd) throws UnsupportedCommOperationException {
        throw new UnsupportedCommOperationException();
    }

    @Override
    public Enumeration<CommPortIdentifier> getPortIdentifiers() {
        return null;
    }

    @Override
    public void addPortName(String portName, int portType) {

    }
}
