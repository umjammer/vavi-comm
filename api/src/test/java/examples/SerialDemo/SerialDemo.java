import java.awt.Button;
import java.awt.Choice;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Menu;
import java.awt.MenuBar;
import java.awt.MenuItem;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Properties;
import javax.comm.CommPortIdentifier;


public class SerialDemo extends Frame implements ActionListener {

    final int HEIGHT = 450;
    final int WIDTH = 410;
    private MenuBar mb;
    private Menu fileMenu;
    private MenuItem openItem;
    private MenuItem saveItem;
    private MenuItem exitItem;
    private Button openButton;
    private Button closeButton;
    private Button breakButton;
    private Panel buttonPanel;
    private Panel messagePanel;
    private TextArea messageAreaOut;
    private TextArea messageAreaIn;
    private ConfigurationPanel configurationPanel;
    private SerialParameters parameters = new SerialParameters();
    private SerialConnection connection;
    private Properties props = null;

    public static void main(String[] var0) {
        if (var0.length > 0 && (var0[0].equals("-h") || var0[0].equals("-help"))) {
            System.out.println("usage: java SerialDemo [configuration File]");
            System.exit(1);
        }

        SerialDemo var1 = new SerialDemo(var0);
        var1.setVisible(true);
        var1.repaint();
    }

    public SerialDemo(String[] var1) {
        super("Serial Demo");
        this.addWindowListener(new CloseHandler(this));
        this.mb = new MenuBar();
        this.fileMenu = new Menu("File");
        this.openItem = new MenuItem("Load");
        this.openItem.addActionListener(this);
        this.fileMenu.add(this.openItem);
        this.saveItem = new MenuItem("Save");
        this.saveItem.addActionListener(this);
        this.fileMenu.add(this.saveItem);
        this.exitItem = new MenuItem("Exit");
        this.exitItem.addActionListener(this);
        this.fileMenu.add(this.exitItem);
        this.mb.add(this.fileMenu);
        this.setMenuBar(this.mb);
        this.messagePanel = new Panel();
        this.messagePanel.setLayout(new GridLayout(2, 1));
        this.messageAreaOut = new TextArea();
        this.messagePanel.add(this.messageAreaOut);
        this.messageAreaIn = new TextArea();
        this.messageAreaIn.setEditable(false);
        this.messagePanel.add(this.messageAreaIn);
        this.add(this.messagePanel, "Center");
        this.configurationPanel = new ConfigurationPanel(this);
        this.buttonPanel = new Panel();
        this.openButton = new Button("Open Port");
        this.openButton.addActionListener(this);
        this.buttonPanel.add(this.openButton);
        this.closeButton = new Button("Close Port");
        this.closeButton.addActionListener(this);
        this.closeButton.setEnabled(false);
        this.buttonPanel.add(this.closeButton);
        this.breakButton = new Button("Send Break");
        this.breakButton.addActionListener(this);
        this.breakButton.setEnabled(false);
        this.buttonPanel.add(this.breakButton);
        Panel var2 = new Panel();
        GridBagLayout var3 = new GridBagLayout();
        GridBagConstraints var4 = new GridBagConstraints();
        var2.setLayout(var3);
        var4.gridwidth = 0;
        var3.setConstraints(this.configurationPanel, var4);
        var4.weightx = 1.0;
        var2.add(this.configurationPanel);
        var3.setConstraints(this.buttonPanel, var4);
        var2.add(this.buttonPanel);
        this.add(var2, "South");
        this.parseArgs(var1);
        this.connection = new SerialConnection(this, this.parameters, this.messageAreaOut, this.messageAreaIn);
        this.setConfigurationPanel();
        Dimension var5 = Toolkit.getDefaultToolkit().getScreenSize();
        this.setLocation(var5.width / 2 - 205, var5.height / 2 - 225);
        this.setSize(410, 450);
    }

    public void setConfigurationPanel() {
        this.configurationPanel.setConfigurationPanel();
    }

    public void actionPerformed(ActionEvent var1) {
        String var2 = var1.getActionCommand();
        FileDialog var3;
        String var4;
        String var5;
        if (var2.equals("Load")) {
            if (this.connection.isOpen()) {
                new AlertDialog(this, "Port Open!", "Configuration may not", "be loaded", "while a port is open.");
            } else {
                var3 = new FileDialog(this, "Load Port Configuration", 0);
                var3.setVisible(true);
                var4 = var3.getFile();
                if (var4 != null) {
                    var5 = var3.getDirectory();
                    File var6 = new File(var5 + var4);

                    try {
                        FileInputStream var7 = new FileInputStream(var6);
                        this.props = new Properties();
                        this.props.load(var7);
                        var7.close();
                    } catch (FileNotFoundException var9) {
                        System.err.println(var9);
                    } catch (IOException var10) {
                        System.err.println(var10);
                    }

                    this.loadParams();
                }
            }
        }

        if (var2.equals("Save")) {
            this.configurationPanel.setParameters();
            var3 = new FileDialog(this, "Save Port Configuration", 1);
            var3.setFile("serialdemo.properties");
            var3.setVisible(true);
            var4 = var3.getFile();
            var5 = var3.getDirectory();
            if (var4 != null && var5 != null) {
                this.writeFile(var5 + var4);
            }
        }

        if (var2.equals("Exit")) {
            this.shutdown();
        }

        if (var2.equals("Open Port")) {
            this.openButton.setEnabled(false);
            Cursor var11 = this.getCursor();
            this.setNewCursor(Cursor.getPredefinedCursor(3));
            this.configurationPanel.setParameters();

            try {
                this.connection.openConnection();
            } catch (SerialConnectionException var8) {
                new AlertDialog(this, "Error Opening Port!", "Error opening port,", var8.getMessage() + ".", "Select new settings, try again.");
                this.openButton.setEnabled(true);
                this.setNewCursor(var11);
                return;
            }

            this.portOpened();
            this.setNewCursor(var11);
        }

        if (var2.equals("Close Port")) {
            this.portClosed();
        }

        if (var2.equals("Send Break")) {
            this.connection.sendBreak();
        }

    }

    public synchronized void writeProps(Properties var1, String var2) {
        PrintWriter var3 = new PrintWriter(System.out, true);
        boolean var4 = false;
        if (var2 != null) {
            var3.write(35);
            var3.println(var2);
        }

        Enumeration var5 = var1.keys();

        while (var5.hasMoreElements()) {
            String var6 = (String) var5.nextElement();
            var3.print(var6);
            var3.write(61);
            String var7 = (String) var1.get(var6);
            int var8 = var7.length();
            boolean var9 = false;

            for (int var10 = 0; var10 < var8; ++var10) {
                char var11 = var7.charAt(var10);
                switch (var11) {
                    case '\t':
                        var3.write(92);
                        var3.write(116);
                        break;
                    case '\n':
                        var3.write(92);
                        var3.write(110);
                        break;
                    case '\r':
                        var3.write(92);
                        var3.write(114);
                        break;
                    case '\\':
                        var3.write(92);
                        var3.write(92);
                        break;
                    default:
                        var3.write(var11);
                }

                var9 = false;
            }

            var3.write(10);
        }

    }

    public void portOpened() {
        this.openButton.setEnabled(false);
        this.closeButton.setEnabled(true);
        this.breakButton.setEnabled(true);
    }

    public void portClosed() {
        this.connection.closeConnection();
        this.openButton.setEnabled(true);
        this.closeButton.setEnabled(false);
        this.breakButton.setEnabled(false);
    }

    private void setNewCursor(Cursor var1) {
        this.setCursor(var1);
        this.messageAreaIn.setCursor(var1);
        this.messageAreaOut.setCursor(var1);
    }

    private void writeFile(String var1) {
        FileOutputStream var3 = null;
        Properties var2 = new Properties();
        var2.put("portName", this.parameters.getPortName());
        var2.put("baudRate", this.parameters.getBaudRateString());
        var2.put("flowControlIn", this.parameters.getFlowControlInString());
        var2.put("flowControlOut", this.parameters.getFlowControlOutString());
        var2.put("parity", this.parameters.getParityString());
        var2.put("databits", this.parameters.getDatabitsString());
        var2.put("stopbits", this.parameters.getStopbitsString());

        try {
            var3 = new FileOutputStream(var1);
        } catch (IOException var7) {
            System.out.println("Could not open file for writiing");
        }

        try {
            this.writeProps(var2, "Serial Demo poperties");
        } catch (Exception var6) {
        }

        try {
            var3.close();
        } catch (IOException var5) {
            System.out.println("Could not close file for writiing");
        }

    }

    private void shutdown() {
        this.connection.closeConnection();
        System.exit(1);
    }

    private void parseArgs(String[] var1) {
        if (var1.length >= 1) {
            File var2 = new File(var1[0]);
            if (!var2.exists()) {
                var2 = new File(System.getProperty("user.dir") + System.getProperty("path.separator") + var1[0]);
            }

            if (var2.exists()) {
                try {
                    FileInputStream var3 = new FileInputStream(var2);
                    this.props = new Properties();
                    this.props.load(var3);
                    var3.close();
                    this.loadParams();
                } catch (IOException var4) {
                }
            }

        }
    }

    private void loadParams() {
        this.parameters.setPortName(this.props.getProperty("portName"));
        this.parameters.setBaudRate(this.props.getProperty("baudRate"));
        this.parameters.setFlowControlIn(this.props.getProperty("flowControlIn"));
        this.parameters.setFlowControlOut(this.props.getProperty("flowControlOut"));
        this.parameters.setParity(this.props.getProperty("parity"));
        this.parameters.setDatabits(this.props.getProperty("databits"));
        this.parameters.setStopbits(this.props.getProperty("stopbits"));
        this.setConfigurationPanel();
    }

    class CloseHandler extends WindowAdapter {

        SerialDemo sd;

        public CloseHandler(SerialDemo var2) {
            this.sd = var2;
        }

        public void windowClosing(WindowEvent var1) {
            this.sd.shutdown();
        }
    }

    class ConfigurationPanel extends Panel implements ItemListener {

        private Frame parent;
        private Label portNameLabel;
        private Choice portChoice;
        private Label baudLabel;
        private Choice baudChoice;
        private Label flowControlInLabel;
        private Choice flowChoiceIn;
        private Label flowControlOutLabel;
        private Choice flowChoiceOut;
        private Label databitsLabel;
        private Choice databitsChoice;
        private Label stopbitsLabel;
        private Choice stopbitsChoice;
        private Label parityLabel;
        private Choice parityChoice;

        public ConfigurationPanel(Frame var2) {
            this.parent = var2;
            this.setLayout(new GridLayout(4, 4));
            this.portNameLabel = new Label("Port Name:", 0);
            this.add(this.portNameLabel);
            this.portChoice = new Choice();
            this.portChoice.addItemListener(this);
            this.add(this.portChoice);
            this.listPortChoices();
            this.portChoice.select(SerialDemo.this.parameters.getPortName());
            this.baudLabel = new Label("Baud Rate:", 0);
            this.add(this.baudLabel);
            this.baudChoice = new Choice();
            this.baudChoice.addItem("300");
            this.baudChoice.addItem("2400");
            this.baudChoice.addItem("9600");
            this.baudChoice.addItem("14400");
            this.baudChoice.addItem("28800");
            this.baudChoice.addItem("38400");
            this.baudChoice.addItem("57600");
            this.baudChoice.addItem("152000");
            this.baudChoice.select(Integer.toString(SerialDemo.this.parameters.getBaudRate()));
            this.baudChoice.addItemListener(this);
            this.add(this.baudChoice);
            this.flowControlInLabel = new Label("Flow Control In:", 0);
            this.add(this.flowControlInLabel);
            this.flowChoiceIn = new Choice();
            this.flowChoiceIn.addItem("None");
            this.flowChoiceIn.addItem("Xon/Xoff In");
            this.flowChoiceIn.addItem("RTS/CTS In");
            this.flowChoiceIn.select(SerialDemo.this.parameters.getFlowControlInString());
            this.flowChoiceIn.addItemListener(this);
            this.add(this.flowChoiceIn);
            this.flowControlOutLabel = new Label("Flow Control Out:", 0);
            this.add(this.flowControlOutLabel);
            this.flowChoiceOut = new Choice();
            this.flowChoiceOut.addItem("None");
            this.flowChoiceOut.addItem("Xon/Xoff Out");
            this.flowChoiceOut.addItem("RTS/CTS Out");
            this.flowChoiceOut.select(SerialDemo.this.parameters.getFlowControlOutString());
            this.flowChoiceOut.addItemListener(this);
            this.add(this.flowChoiceOut);
            this.databitsLabel = new Label("Data Bits:", 0);
            this.add(this.databitsLabel);
            this.databitsChoice = new Choice();
            this.databitsChoice.addItem("5");
            this.databitsChoice.addItem("6");
            this.databitsChoice.addItem("7");
            this.databitsChoice.addItem("8");
            this.databitsChoice.select(SerialDemo.this.parameters.getDatabitsString());
            this.databitsChoice.addItemListener(this);
            this.add(this.databitsChoice);
            this.stopbitsLabel = new Label("Stop Bits:", 0);
            this.add(this.stopbitsLabel);
            this.stopbitsChoice = new Choice();
            this.stopbitsChoice.addItem("1");
            this.stopbitsChoice.addItem("1.5");
            this.stopbitsChoice.addItem("2");
            this.stopbitsChoice.select(SerialDemo.this.parameters.getStopbitsString());
            this.stopbitsChoice.addItemListener(this);
            this.add(this.stopbitsChoice);
            this.parityLabel = new Label("Parity:", 0);
            this.add(this.parityLabel);
            this.parityChoice = new Choice();
            this.parityChoice.addItem("None");
            this.parityChoice.addItem("Even");
            this.parityChoice.addItem("Odd");
            this.parityChoice.select("None");
            this.parityChoice.select(SerialDemo.this.parameters.getParityString());
            this.parityChoice.addItemListener(this);
            this.add(this.parityChoice);
        }

        public void setConfigurationPanel() {
            this.portChoice.select(SerialDemo.this.parameters.getPortName());
            this.baudChoice.select(SerialDemo.this.parameters.getBaudRateString());
            this.flowChoiceIn.select(SerialDemo.this.parameters.getFlowControlInString());
            this.flowChoiceOut.select(SerialDemo.this.parameters.getFlowControlOutString());
            this.databitsChoice.select(SerialDemo.this.parameters.getDatabitsString());
            this.stopbitsChoice.select(SerialDemo.this.parameters.getStopbitsString());
            this.parityChoice.select(SerialDemo.this.parameters.getParityString());
        }

        public void setParameters() {
            SerialDemo.this.parameters.setPortName(this.portChoice.getSelectedItem());
            SerialDemo.this.parameters.setBaudRate(this.baudChoice.getSelectedItem());
            SerialDemo.this.parameters.setFlowControlIn(this.flowChoiceIn.getSelectedItem());
            SerialDemo.this.parameters.setFlowControlOut(this.flowChoiceOut.getSelectedItem());
            SerialDemo.this.parameters.setDatabits(this.databitsChoice.getSelectedItem());
            SerialDemo.this.parameters.setStopbits(this.stopbitsChoice.getSelectedItem());
            SerialDemo.this.parameters.setParity(this.parityChoice.getSelectedItem());
        }

        void listPortChoices() {
            Enumeration var2 = CommPortIdentifier.getPortIdentifiers();

            while (var2.hasMoreElements()) {
                CommPortIdentifier var1 = (CommPortIdentifier) var2.nextElement();
                if (var1.getPortType() == 1) {
                    this.portChoice.addItem(var1.getName());
                }
            }

            this.portChoice.select(SerialDemo.this.parameters.getPortName());
        }

        public void itemStateChanged(ItemEvent var1) {
            if (SerialDemo.this.connection.isOpen()) {
                if (var1.getItemSelectable() == this.portChoice) {
                    new AlertDialog(this.parent, "Port Open!", "Port can not", "be changed", "while a port is open.");
                    this.setConfigurationPanel();
                    return;
                }

                this.setParameters();

                try {
                    SerialDemo.this.connection.setConnectionParameters();
                } catch (SerialConnectionException var4) {
                    new AlertDialog(this.parent, "Unsupported Configuration!", "Configuration Parameter unsupported,", "select new value.", "Returning to previous configuration.");
                    this.setConfigurationPanel();
                }
            } else {
                this.setParameters();
            }

        }
    }
}
