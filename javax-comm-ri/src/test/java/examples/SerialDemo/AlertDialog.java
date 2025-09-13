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

    public AlertDialog(Frame owner, String title, String lebel1, String lebel2, String lebel3) {
        super(owner, title, true);
        Panel centerPanel = new Panel();
        centerPanel.setLayout(new GridLayout(3, 1));
        centerPanel.add(new Label(lebel1, 1));
        centerPanel.add(new Label(lebel2, 1));
        centerPanel.add(new Label(lebel3, 1));
        this.add(centerPanel, "Center");
        Panel buttonPanel = new Panel();
        Button button = new Button("OK");
        button.addActionListener(this);
        buttonPanel.add(button);
        this.add(buttonPanel, "South");
        FontMetrics fontMetrics = this.getFontMetrics(this.getFont());
        int width = Math.max(fontMetrics.stringWidth(lebel1), Math.max(fontMetrics.stringWidth(lebel2), fontMetrics.stringWidth(lebel3)));
        this.setSize(width + 40, 150);
        this.setLocation(owner.getLocationOnScreen().x + 30, owner.getLocationOnScreen().y + 30);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        this.setVisible(false);
        this.dispose();
    }
}
