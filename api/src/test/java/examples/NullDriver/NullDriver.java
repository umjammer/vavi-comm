import java.io.IOException;
import javax.comm.CommDriver;
import javax.comm.CommPort;
import javax.comm.CommPortIdentifier;


public class NullDriver implements CommDriver {

    public void initialize() {
        CommPortIdentifier.addPortName("SerialPort1", 1, this);
        CommPortIdentifier.addPortName("SerialPort2", 1, this);
    }

    public CommPort getCommPort(String var1, int var2) {
        NullSerialPort var3 = null;

        try {
            switch (var2) {
                case 1:
                    var3 = new NullSerialPort(var1);
                case 2:
            }
        } catch (IOException var5) {
        }

        return var3;
    }
}
