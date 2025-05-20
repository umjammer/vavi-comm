package javax.comm;

import java.util.EventListener;

public interface SerialPortEventListener extends EventListener {
   void serialEvent(SerialPortEvent var1);
}
