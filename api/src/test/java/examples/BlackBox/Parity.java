package examples.BlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;


class Parity extends Choice implements ItemListener {

    private final SerialPortDisplay owner;

    public Parity(SerialPortDisplay var1) {
        this.add("Unknown");
        this.add("None");
        this.add("Odd");
        this.add("Even");
        this.addItemListener(this);
        this.owner = var1;
    }

    protected void showValue() {
        if (this.owner.open) {
            switch (this.owner.port.getParity()) {
                case 0:
                    this.select("None");
                    break;
                case 1:
                    this.select("Odd");
                    break;
                case 2:
                    this.select("Even");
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
            case "None" -> var4 = 0;
            case "Odd" -> var4 = 1;
            case "Even" -> var4 = 2;
            default -> this.showValue();
        }

        SerialPort var2 = this.owner.port;
        if (var4 > 0 && var2 != null) {
            try {
                var2.setSerialPortParams(var2.getBaudRate(), var2.getDataBits(), var2.getStopBits(), var4);
            } catch (UnsupportedCommOperationException var6) {
                System.out.println("Cannot set parity to " + var3 + " for port " + var2.getName());
            }
        }

        this.owner.showValues();
    }
}
