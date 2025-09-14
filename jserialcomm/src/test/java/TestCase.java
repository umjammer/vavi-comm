/*
 * Copyright (c) 2025 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.TimeoutException;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortTimeoutException;
import vavi.util.Debug;
import vavi.util.properties.annotation.Property;
import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;


/**
 * TestCase.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2025-09-09 nsano initial version <br>
 */
@PropsEntity(url = "file:local.properties")
class TestCase {

    static boolean localPropertiesExists() {
        return Files.exists(Paths.get("local.properties"));
    }

    static {
        System.setProperty("javax.comm.CommDriver", "vavi.comm.jserialcomm.JSerialCommDriver");
    }

    @Property
    String portDir;

    @Property
    String portName1;

    @Property
    String portName2;

    @BeforeEach
    protected void before() throws Exception {
        if (localPropertiesExists()) {
            PropsEntity.Util.bind(this);
        }
    }

    @Test
    @DisplayName("raw api")
    @EnabledIfSystemProperty(named = "vavi.test", matches = "ide")
    void test1() throws Exception {
        for (SerialPort serialPort : SerialPort.getCommPorts()) {
            System.err.println(serialPort.getSystemPortPath());
        }

Debug.print("port1: " + portDir + portName1);
        SerialPort sp1 = SerialPort.getCommPort(portDir + portName1);
        sp1.openPort();

        OutputStream os = sp1.getOutputStream();
        for (char c : "Hello World! from Java %tT\n".formatted(System.currentTimeMillis()).toCharArray()) {
            os.write(c);
        }

Debug.print("port2: " + portDir + portName2);
        SerialPort sp2 = SerialPort.getCommPort(portDir + portName2);
        sp2.openPort();

        InputStream is = sp2.getInputStream();
        while (true) {
            try {
                int r = is.read();
                if (r < 0) break;
                System.out.print((char) r);
            } catch (IOException e) {
Debug.print("EOF: " + e.getMessage());
                break;
            }
        }

        sp2.closePort();
        sp1.closePort();
    }
}
