package examples.SerialDemo;

import java.awt.Button;
import java.awt.Dialog;
import java.awt.FontMetrics;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class PortRequestedDialog extends Dialog implements ActionListener {

    private final SerialDemo parent;

    public PortRequestedDialog(SerialDemo var1) {
        super(var1, "Port Requested!", true);
        this.parent = var1;
        String var2 = "Your port has been requested";
        String var3 = "by an other application.";
        String var4 = "Do you want to give up your port?";
        Panel var5 = new Panel();
        var5.setLayout(new GridLayout(3, 1));
        var5.add(new Label(var2, 1));
        var5.add(new Label(var3, 1));
        var5.add(new Label(var4, 1));
        this.add(var5, "Center");
        Panel var6 = new Panel();
        Button var7 = new Button("Yes");
        var7.addActionListener(this);
        var6.add(var7);
        Button var8 = new Button("No");
        var8.addActionListener(this);
        var6.add(var8);
        this.add(var6, "South");
        FontMetrics var9 = this.getFontMetrics(this.getFont());
        int var10 = Math.max(var9.stringWidth(var2), Math.max(var9.stringWidth(var3), var9.stringWidth(var4)));
        this.setSize(var10 + 40, 150);
        this.setLocation(var1.getLocationOnScreen().x + 30, var1.getLocationOnScreen().y + 30);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        String var2 = var1.getActionCommand();
        if (var2.equals("Yes")) {
            this.parent.portClosed();
        }

        this.setVisible(false);
        this.dispose();
    }
}
