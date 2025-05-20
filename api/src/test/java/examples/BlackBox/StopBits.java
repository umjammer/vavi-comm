package examples.BlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;


class StopBits extends Choice implements ItemListener {

    private final SerialPortDisplay owner;

    public StopBits(SerialPortDisplay var1) {
        this.add("Unknown");
        this.add("1");
        this.add("1.5");
        this.add("2");
        this.addItemListener(this);
        this.owner = var1;
    }

    protected void showValue() {
        if (this.owner.open) {
            SerialPortDisplay var10000;
            switch (this.owner.port.getStopBits()) {
                case 1:
                    this.select("1");
                    ++this.owner.numDataBits;
                    break;
                case 2:
                    this.select("2");
                    var10000 = this.owner;
                    var10000.numDataBits += 2;
                    break;
                case 3:
                    this.select("1.5");
                    var10000 = this.owner;
                    var10000.numDataBits += 2;
                    break;
                default:
                    this.select("Unknown");
            }
        } else {
            this.select("Unknown");
        }

    }

    @Override
    public void itemStateChanged(ItemEvent var1) {
        String var3 = (String) var1.getItem();
        byte var4 = 0;
        switch (var3) {
            case "1" -> var4 = 1;
            case "2" -> var4 = 2;
            case "1.5" -> var4 = 3;
            default -> this.showValue();
        }

        SerialPort var2 = this.owner.port;
        if (var4 > 0 && var2 != null) {
            try {
                var2.setSerialPortParams(var2.getBaudRate(), var2.getDataBits(), var4, var2.getParity());
            } catch (UnsupportedCommOperationException var6) {
                System.out.println("Cannot set stop bit size to " + var3 + " for port " + var2.getName());
            }
        }

        this.owner.showValues();
    }
}
