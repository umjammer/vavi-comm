package examples.BlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;


class Parity extends Choice implements ItemListener {

    private final SerialPortDisplay owner;

    public Parity(SerialPortDisplay owner) {
        this.add("Unknown");
        this.add("None");
        this.add("Odd");
        this.add("Even");
        this.addItemListener(this);
        this.owner = owner;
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
    public void itemStateChanged(ItemEvent event) {
        String item = (String) event.getItem();
        byte parity = 0;
        switch (item) {
            case "None" -> parity = 0;
            case "Odd" -> parity = 1;
            case "Even" -> parity = 2;
            default -> this.showValue();
        }

        SerialPort port = this.owner.port;
        if (parity > 0 && port != null) {
            try {
                port.setSerialPortParams(port.getBaudRate(), port.getDataBits(), port.getStopBits(), parity);
            } catch (UnsupportedCommOperationException e) {
                System.out.println("Cannot set parity to " + item + " for port " + port.getName());
            }
        }

        this.owner.showValues();
    }
}
