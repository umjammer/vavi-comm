/*
 * Copyright (c) 2025 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.comm.CommPortIdentifier;
import javax.comm.SerialPort;

import vavi.util.Debug;
import vavi.util.properties.annotation.Property;
import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;


/**
 * TestCase. (PureJavaComm)
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2025-05-22 nsano initial version <br>
 */
@PropsEntity(url = "file:local.properties")
class TestCase {

    static boolean localPropertiesExists() {
        return Files.exists(Paths.get("local.properties"));
    }

    static {
        System.setProperty("javax.comm.CommDriver", "purejavacomm.PureJavaCommDriver");
    }

    @Property
    String portDir;

    @Property
    String portNamePattern;

    @Property
    String portName1;

    @Property
    String portName2;

    @BeforeEach
    protected void before() throws Exception {
        if (localPropertiesExists()) {
            PropsEntity.Util.bind(this);
        }

        System.setProperty("purejavacomm.device.dir", portDir);
        System.setProperty("purejavacomm.portnamepattern", portNamePattern);
    }

    @Test
    @DisplayName("spi")
    @EnabledIfSystemProperty(named = "vavi.test", matches = "ide")
    void test0() throws Exception {

Debug.print("port1: " + portDir + portName1);
        CommPortIdentifier cpi1 = CommPortIdentifier.getPortIdentifier(portName1);
        SerialPort sp1 = (SerialPort) cpi1.open(TestCase.class.getSimpleName(), 1000);

        OutputStream os = sp1.getOutputStream();
        for (char c : "Hello World! from PureJavaComm\n".toCharArray()) {
            os.write(c);
        }

Debug.print("port2: " + portDir + portName2);
        CommPortIdentifier cpi2 = CommPortIdentifier.getPortIdentifier(portName2);
        SerialPort sp2 = (SerialPort) cpi2.open(TestCase.class.getSimpleName(), 1000);

        InputStream is = sp2.getInputStream();
        while (true) {
            int r = is.read();
            if (r < 0) break;
            System.out.print((char) r);
        }

        sp2.close();
        sp1.close();
    }
}
