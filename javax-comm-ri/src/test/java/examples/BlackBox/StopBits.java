package examples.BlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;

import static javax.comm.SerialPort.STOPBITS_1;
import static javax.comm.SerialPort.STOPBITS_1_5;
import static javax.comm.SerialPort.STOPBITS_2;


class StopBits extends Choice implements ItemListener {

    private final SerialPortDisplay owner;

    public StopBits(SerialPortDisplay owner) {
        this.add("Unknown");
        this.add("1");
        this.add("1.5");
        this.add("2");
        this.addItemListener(this);
        this.owner = owner;
    }

    protected void showValue() {
        if (this.owner.open) {
            switch (this.owner.port.getStopBits()) {
                case STOPBITS_1:
                    this.select("1");
                    ++this.owner.numDataBits;
                    break;
                case STOPBITS_2:
                    this.select("2");
                    this.owner.numDataBits += 2;
                    break;
                case STOPBITS_1_5:
                    this.select("1.5");
                    this.owner.numDataBits += 2;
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
        int size = 0;
        switch (item) {
            case "1" -> size = STOPBITS_1;
            case "2" -> size = STOPBITS_2;
            case "1.5" -> size = STOPBITS_1_5;
            default -> this.showValue();
        }

        SerialPort port = this.owner.port;
        if (size > 0 && port != null) {
            try {
                port.setSerialPortParams(port.getBaudRate(), port.getDataBits(), size, port.getParity());
            } catch (UnsupportedCommOperationException e) {
                System.out.println("Cannot set stop bit size to " + item + " for port " + port.getName());
            }
        }

        this.owner.showValues();
    }
}
