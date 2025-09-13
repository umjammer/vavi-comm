package examples.BlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;

import static javax.comm.SerialPort.PARITY_EVEN;
import static javax.comm.SerialPort.PARITY_NONE;
import static javax.comm.SerialPort.PARITY_ODD;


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
                case PARITY_NONE:
                    this.select("None");
                    break;
                case PARITY_ODD:
                    this.select("Odd");
                    break;
                case PARITY_EVEN:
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
        int parity = PARITY_NONE;
        switch (item) {
            case "None" -> parity = PARITY_NONE;
            case "Odd" -> parity = PARITY_ODD;
            case "Even" -> parity = PARITY_EVEN;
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
