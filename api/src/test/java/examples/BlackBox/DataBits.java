import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;


class DataBits extends Choice implements ItemListener {

    private SerialPortDisplay owner;

    public DataBits(SerialPortDisplay var1) {
        this.add("Unknown");
        this.add("5");
        this.add("6");
        this.add("7");
        this.add("8");
        this.addItemListener(this);
        this.owner = var1;
    }

    protected void showValue() {
        if (this.owner.open) {
            SerialPortDisplay var10000;
            switch (this.owner.port.getDataBits()) {
                case 5:
                    this.select("5");
                    var10000 = this.owner;
                    var10000.numDataBits += 5;
                    break;
                case 6:
                    this.select("6");
                    var10000 = this.owner;
                    var10000.numDataBits += 6;
                    break;
                case 7:
                    this.select("7");
                    var10000 = this.owner;
                    var10000.numDataBits += 7;
                    break;
                case 8:
                    this.select("8");
                    var10000 = this.owner;
                    var10000.numDataBits += 8;
                    break;
                default:
                    this.select("Unknown");
            }
        } else {
            this.select("Unknown");
        }

    }

    public void itemStateChanged(ItemEvent var1) {
        String var3 = (String) var1.getItem();
        byte var4 = 0;
        if (var3.equals("5")) {
            var4 = 5;
        } else if (var3.equals("6")) {
            var4 = 6;
        } else if (var3.equals("7")) {
            var4 = 7;
        } else if (var3.equals("8")) {
            var4 = 8;
        } else {
            this.showValue();
        }

        SerialPort var2 = this.owner.port;
        if (var4 > 0 && var2 != null) {
            try {
                var2.setSerialPortParams(var2.getBaudRate(), var4, var2.getStopBits(), var2.getParity());
            } catch (UnsupportedCommOperationException var6) {
                System.out.println("Cannot set data bit size to " + var3 + " for port " + var2.getName());
            }
        }

        this.owner.showValues();
    }
}
