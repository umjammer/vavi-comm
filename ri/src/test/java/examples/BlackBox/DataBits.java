package examples.BlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;

import static javax.comm.SerialPort.DATABITS_5;
import static javax.comm.SerialPort.DATABITS_6;
import static javax.comm.SerialPort.DATABITS_7;
import static javax.comm.SerialPort.DATABITS_8;


class DataBits extends Choice implements ItemListener {

    private final SerialPortDisplay owner;

    public DataBits(SerialPortDisplay owner) {
        this.add("Unknown");
        this.add("5");
        this.add("6");
        this.add("7");
        this.add("8");
        this.addItemListener(this);
        this.owner = owner;
    }

    protected void showValue() {
        if (this.owner.open) {
            switch (this.owner.port.getDataBits()) {
                case DATABITS_5:
                    this.select("5");
                    this.owner.numDataBits += DATABITS_5;
                    break;
                case DATABITS_6:
                    this.select("6");
                    this.owner.numDataBits += DATABITS_6;
                    break;
                case DATABITS_7:
                    this.select("7");
                    this.owner.numDataBits += DATABITS_7;
                    break;
                case DATABITS_8:
                    this.select("8");
                    this.owner.numDataBits += DATABITS_8;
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
        int dataBits = 0;
        switch (item) {
            case "5" -> dataBits = DATABITS_5;
            case "6" -> dataBits = DATABITS_6;
            case "7" -> dataBits = DATABITS_7;
            case "8" -> dataBits = DATABITS_8;
            default -> this.showValue();
        }

        SerialPort port = this.owner.port;
        if (dataBits > 0 && port != null) {
            try {
                port.setSerialPortParams(port.getBaudRate(), dataBits, port.getStopBits(), port.getParity());
            } catch (UnsupportedCommOperationException e) {
                System.out.println("Cannot set data bit size to " + item + " for port " + port.getName());
            }
        }

        this.owner.showValues();
    }
}
