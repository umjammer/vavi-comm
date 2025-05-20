import java.awt.Choice;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.comm.ParallelPort;
import javax.comm.UnsupportedCommOperationException;


class LPTMode extends Choice implements ItemListener {

    private ParallelPortDisplay owner;

    public LPTMode(ParallelPortDisplay var1) {
        this.add("Unknown");
        this.add("Any");
        this.add("ECP");
        this.add("EPP");
        this.add("NIBBLE");
        this.add("PS2");
        this.add("SPP");
        this.addItemListener(this);
        this.owner = var1;
    }

    protected void showValue() {
        ParallelPort var1 = this.owner.port;
        if (this.owner.open) {
            switch (this.owner.port.getMode()) {
                case 0:
                    this.select("Any");
                    break;
                case 1:
                    this.select("SPP");
                    break;
                case 2:
                    this.select("PS2");
                    break;
                case 3:
                    this.select("EPP");
                    break;
                case 4:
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

    public void itemStateChanged(ItemEvent var1) {
        String var3 = (String) var1.getItem();
        boolean var4 = false;
        byte var7;
        if (var3.equals("Any")) {
            var7 = 0;
        } else if (var3.equals("ECP")) {
            var7 = 4;
        } else if (var3.equals("EPP")) {
            var7 = 3;
        } else if (var3.equals("NIBBLE")) {
            var7 = 5;
        } else if (var3.equals("PS2")) {
            var7 = 2;
        } else {
            if (!var3.equals("SPP")) {
                this.showValue();
                return;
            }

            var7 = 1;
        }

        ParallelPort var2 = this.owner.port;
        if (var2 != null) {
            try {
                var2.setMode(var7);
            } catch (UnsupportedCommOperationException var6) {
                System.out.println("Cannot set mode to " + var3 + " for port " + var2.getName());
            }
        }

        this.owner.showValues();
    }
}
