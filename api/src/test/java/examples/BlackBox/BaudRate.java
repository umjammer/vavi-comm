import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;


class BaudRate extends Choice implements ItemListener {

    private SerialPortDisplay owner;

    public BaudRate(SerialPortDisplay var1) {
        this.add("Unknown");
        this.add("50");
        this.add("75");
        this.add("110");
        this.add("134");
        this.add("150");
        this.add("200");
        this.add("300");
        this.add("600");
        this.add("1200");
        this.add("1800");
        this.add("2400");
        this.add("4800");
        this.add("9600");
        this.add("19200");
        this.add("28800");
        this.add("38400");
        this.add("57600");
        this.add("115200");
        this.addItemListener(this);
        this.owner = var1;
    }

    protected void showValue() {
        SerialPort var1 = this.owner.port;
        if (this.owner.open) {
            this.select((new Integer(var1.getBaudRate())).toString());
        } else {
            this.select("Unknown");
        }

    }

    public void itemStateChanged(ItemEvent var1) {
        String var3 = (String) var1.getItem();
        boolean var4 = false;
        if (var3.equals("Unknown")) {
            this.showValue();
        } else {
            int var7 = new Integer(var3);
            SerialPort var2 = this.owner.port;
            if (var7 > 0 && var2 != null) {
                try {
                    var2.setSerialPortParams(var7, var2.getDataBits(), var2.getStopBits(), var2.getParity());
                } catch (UnsupportedCommOperationException var6) {
                    System.out.println("Cannot set baud rate to " + var3 + " for port " + var2.getName());
                }
            }

            this.owner.showValues();
        }
    }
}
