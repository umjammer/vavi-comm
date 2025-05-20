package examples.SerialDemo;

import java.awt.Button;
import java.awt.Dialog;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class AlertDialog extends Dialog implements ActionListener {

    public AlertDialog(Frame var1, String var2, String var3, String var4, String var5) {
        super(var1, var2, true);
        Panel var6 = new Panel();
        var6.setLayout(new GridLayout(3, 1));
        var6.add(new Label(var3, 1));
        var6.add(new Label(var4, 1));
        var6.add(new Label(var5, 1));
        this.add(var6, "Center");
        Panel var7 = new Panel();
        Button var8 = new Button("OK");
        var8.addActionListener(this);
        var7.add(var8);
        this.add(var7, "South");
        FontMetrics var9 = this.getFontMetrics(this.getFont());
        int var10 = Math.max(var9.stringWidth(var3), Math.max(var9.stringWidth(var4), var9.stringWidth(var5)));
        this.setSize(var10 + 40, 150);
        this.setLocation(var1.getLocationOnScreen().x + 30, var1.getLocationOnScreen().y + 30);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        this.setVisible(false);
        this.dispose();
    }
}
