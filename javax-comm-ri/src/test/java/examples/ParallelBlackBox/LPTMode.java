package examples.ParallelBlackBox;

import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.ParallelPort;
import javax.comm.UnsupportedCommOperationException;

import static javax.comm.ParallelPort.LPT_MODE_ANY;
import static javax.comm.ParallelPort.LPT_MODE_ECP;
import static javax.comm.ParallelPort.LPT_MODE_EPP;
import static javax.comm.ParallelPort.LPT_MODE_PS2;
import static javax.comm.ParallelPort.LPT_MODE_SPP;


class LPTMode extends Choice implements ItemListener {

    private final ParallelPortDisplay owner;

    public LPTMode(ParallelPortDisplay owner) {
        this.add("Unknown");
        this.add("Any");
        this.add("ECP");
        this.add("EPP");
        this.add("NIBBLE");
        this.add("PS2");
        this.add("SPP");
        this.addItemListener(this);
        this.owner = owner;
    }

    protected void showValue() {
        ParallelPort port = this.owner.port;
        if (this.owner.open) {
            switch (this.owner.port.getMode()) {
                case LPT_MODE_ANY:
                    this.select("Any");
                    break;
                case LPT_MODE_SPP:
                    this.select("SPP");
                    break;
                case LPT_MODE_PS2:
                    this.select("PS2");
                    break;
                case LPT_MODE_EPP:
                    this.select("EPP");
                    break;
                case LPT_MODE_ECP:
                    this.select("ECP");
                    break;
                case 5:
                    this.select("NIBBLE");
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
        int mode;
        switch (item) {
            case "Any" -> mode = 0;
            case "ECP" -> mode = 4;
            case "EPP" -> mode = 3;
            case "NIBBLE" -> mode = 5;
            case "PS2" -> mode = 2;
            default -> {
                if (!item.equals("SPP")) {
                    this.showValue();
                    return;
                }

                mode = 1;
            }
        }

        ParallelPort port = this.owner.port;
        if (port != null) {
            try {
                port.setMode(mode);
            } catch (UnsupportedCommOperationException e) {
                System.out.println("Cannot set mode to " + item + " for port " + port.getName());
            }
        }

        this.owner.showValues();
    }
}
