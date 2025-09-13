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

    public PortRequestedDialog(SerialDemo owner) {
        super(owner, "Port Requested!", true);
        this.parent = owner;
        String text1 = "Your port has been requested";
        String text2 = "by an other application.";
        String text3 = "Do you want to give up your port?";
        Panel panel = new Panel();
        panel.setLayout(new GridLayout(3, 1));
        panel.add(new Label(text1, 1));
        panel.add(new Label(text2, 1));
        panel.add(new Label(text3, 1));
        this.add(panel, "Center");
        Panel centerPanel = new Panel();
        Button buttonYes = new Button("Yes");
        buttonYes.addActionListener(this);
        centerPanel.add(buttonYes);
        Button buttonNo = new Button("No");
        buttonNo.addActionListener(this);
        centerPanel.add(buttonNo);
        this.add(centerPanel, "South");
        FontMetrics fontMetrics = this.getFontMetrics(this.getFont());
        int width = Math.max(fontMetrics.stringWidth(text1), Math.max(fontMetrics.stringWidth(text2), fontMetrics.stringWidth(text3)));
        this.setSize(width + 40, 150);
        this.setLocation(owner.getLocationOnScreen().x + 30, owner.getLocationOnScreen().y + 30);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        String actionCommand = event.getActionCommand();
        if (actionCommand.equals("Yes")) {
            this.parent.portClosed();
        }

        this.setVisible(false);
        this.dispose();
    }
}
