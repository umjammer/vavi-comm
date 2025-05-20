package examples.BlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;


class BaudRate extends Choice implements ItemListener {

    private final SerialPortDisplay owner;

    public BaudRate(SerialPortDisplay owner) {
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
        this.owner = owner;
    }

    protected void showValue() {
        SerialPort var1 = this.owner.port;
        if (this.owner.open) {
            this.select(String.valueOf(var1.getBaudRate()));
        } else {
            this.select("Unknown");
        }
    }

    @Override
    public void itemStateChanged(ItemEvent event) {
        String item = (String) event.getItem();
        if (item.equals("Unknown")) {
            this.showValue();
        } else {
            int baudRate = Integer.parseInt(item);
            SerialPort port = this.owner.port;
            if (baudRate > 0 && port != null) {
                try {
                    port.setSerialPortParams(baudRate, port.getDataBits(), port.getStopBits(), port.getParity());
                } catch (UnsupportedCommOperationException var6) {
                    System.out.println("Cannot set baud rate to " + item + " for port " + port.getName());
                }
            }

            this.owner.showValues();
        }
    }
}
