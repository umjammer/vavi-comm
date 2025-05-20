public class SerialParameters {

    private String portName;
    private int baudRate;
    private int flowControlIn;
    private int flowControlOut;
    private int databits;
    private int stopbits;
    private int parity;

    public SerialParameters() {
        this("", 9600, 0, 0, 8, 1, 0);
    }

    public SerialParameters(String var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        this.portName = var1;
        this.baudRate = var2;
        this.flowControlIn = var3;
        this.flowControlOut = var4;
        this.databits = var5;
        this.stopbits = var6;
        this.parity = var7;
    }

    public void setPortName(String var1) {
        this.portName = var1;
    }

    public String getPortName() {
        return this.portName;
    }

    public void setBaudRate(int var1) {
        this.baudRate = var1;
    }

    public void setBaudRate(String var1) {
        this.baudRate = Integer.parseInt(var1);
    }

    public int getBaudRate() {
        return this.baudRate;
    }

    public String getBaudRateString() {
        return Integer.toString(this.baudRate);
    }

    public void setFlowControlIn(int var1) {
        this.flowControlIn = var1;
    }

    public void setFlowControlIn(String var1) {
        this.flowControlIn = this.stringToFlow(var1);
    }

    public int getFlowControlIn() {
        return this.flowControlIn;
    }

    public String getFlowControlInString() {
        return this.flowToString(this.flowControlIn);
    }

    public void setFlowControlOut(int var1) {
        this.flowControlOut = var1;
    }

    public void setFlowControlOut(String var1) {
        this.flowControlOut = this.stringToFlow(var1);
    }

    public int getFlowControlOut() {
        return this.flowControlOut;
    }

    public String getFlowControlOutString() {
        return this.flowToString(this.flowControlOut);
    }

    public void setDatabits(int var1) {
        this.databits = var1;
    }

    public void setDatabits(String var1) {
        if (var1.equals("5")) {
            this.databits = 5;
        }

        if (var1.equals("6")) {
            this.databits = 6;
        }

        if (var1.equals("7")) {
            this.databits = 7;
        }

        if (var1.equals("8")) {
            this.databits = 8;
        }

    }

    public int getDatabits() {
        return this.databits;
    }

    public String getDatabitsString() {
        switch (this.databits) {
            case 5:
                return "5";
            case 6:
                return "6";
            case 7:
                return "7";
            case 8:
                return "8";
            default:
                return "8";
        }
    }

    public void setStopbits(int var1) {
        this.stopbits = var1;
    }

    public void setStopbits(String var1) {
        if (var1.equals("1")) {
            this.stopbits = 1;
        }

        if (var1.equals("1.5")) {
            this.stopbits = 3;
        }

        if (var1.equals("2")) {
            this.stopbits = 2;
        }

    }

    public int getStopbits() {
        return this.stopbits;
    }

    public String getStopbitsString() {
        switch (this.stopbits) {
            case 1:
                return "1";
            case 2:
                return "2";
            case 3:
                return "1.5";
            default:
                return "1";
        }
    }

    public void setParity(int var1) {
        this.parity = var1;
    }

    public void setParity(String var1) {
        if (var1.equals("None")) {
            this.parity = 0;
        }

        if (var1.equals("Even")) {
            this.parity = 2;
        }

        if (var1.equals("Odd")) {
            this.parity = 1;
        }

    }

    public int getParity() {
        return this.parity;
    }

    public String getParityString() {
        switch (this.parity) {
            case 0:
                return "None";
            case 1:
                return "Odd";
            case 2:
                return "Even";
            default:
                return "None";
        }
    }

    private int stringToFlow(String var1) {
        if (var1.equals("None")) {
            return 0;
        } else if (var1.equals("Xon/Xoff Out")) {
            return 8;
        } else if (var1.equals("Xon/Xoff In")) {
            return 4;
        } else if (var1.equals("RTS/CTS In")) {
            return 1;
        } else {
            return var1.equals("RTS/CTS Out") ? 2 : 0;
        }
    }

    String flowToString(int var1) {
        switch (var1) {
            case 0:
                return "None";
            case 1:
                return "RTS/CTS In";
            case 2:
                return "RTS/CTS Out";
            case 3:
            case 5:
            case 6:
            case 7:
            default:
                return "None";
            case 4:
                return "Xon/Xoff In";
            case 8:
                return "Xon/Xoff Out";
        }
    }
}
