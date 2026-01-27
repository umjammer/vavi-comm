/*
 * Copyright (c) 2025 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.comm.CommPortIdentifier;
import javax.comm.SerialPort;
import javax.comm.SerialPortEvent;

import vavi.util.Debug;
import vavi.util.properties.annotation.Property;
import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertEquals;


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
        CommPortIdentifier.getPortIdentifiers().asIterator().forEachRemaining(ci -> {
            System.err.println(ci.getName());
        });

        CommPortIdentifier.addPortName(portDir + portName1, CommPortIdentifier.PORT_SERIAL);
        CommPortIdentifier.addPortName(portDir + portName2, CommPortIdentifier.PORT_SERIAL);

        CountDownLatch cdl = new CountDownLatch(1);

Debug.print("port1: " + portDir + portName1);
        CommPortIdentifier cpi1 = CommPortIdentifier.getPortIdentifier(portDir + portName1);
        SerialPort sp1 = (SerialPort) cpi1.open(TestCase.class.getSimpleName(), 1000);

Debug.print("port2: " + portDir + portName2);
        CommPortIdentifier cpi2 = CommPortIdentifier.getPortIdentifier(portDir + portName2);
        SerialPort sp2 = (SerialPort) cpi2.open(TestCase.class.getSimpleName(), 1000);

        InputStream is = sp2.getInputStream();
        while (is.available() > 0) {
            is.read();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        sp2.addEventListener(event -> {
Debug.print("event: " + event);
            if (event.getEventType() == SerialPortEvent.DATA_AVAILABLE) {
                try {
Debug.print("available: " + is.available());
                    while (is.available() > 0) {
                        try {
                            int r = is.read();
                            if (r < 0) break;
                            baos.write((char) r);
                            System.out.print((char) r);
                        } catch (IOException e) {
Debug.print("EOF: " + e.getMessage());
                            break;
                        }
                    }

                    if (baos.toString().endsWith("\n")) {
                         cdl.countDown();
                    }
                } catch (IOException e) {
                    Debug.printStackTrace(e);
                }
            }
        });
        sp2.notifyOnDataAvailable(true);

        String string = "Hello World! from PureJavaComm %tT\n".formatted(System.currentTimeMillis());
        OutputStream os = sp1.getOutputStream();
        for (char c : string.toCharArray()) {
            os.write(c);
        }
        os.flush();

        if (!cdl.await(10, TimeUnit.SECONDS)) {
            Debug.print("timeout");
        }
Debug.print("done");

        assertEquals(string, baos.toString());

        sp2.close();
        sp1.close();
    }

    @Test
    @DisplayName("spi event")
    @EnabledIfSystemProperty(named = "vavi.test", matches = "ide")
    void test2() throws Exception {
        CommPortIdentifier.getPortIdentifiers().asIterator().forEachRemaining(ci -> {
            System.err.println(ci.getName());
        });

        CommPortIdentifier.addPortName(portDir + portName1, CommPortIdentifier.PORT_SERIAL);
        CommPortIdentifier.addPortName(portDir + portName2, CommPortIdentifier.PORT_SERIAL);

        CountDownLatch cdl = new CountDownLatch(1);

Debug.print("port1: " + portDir + portName1);
        CommPortIdentifier si1 = CommPortIdentifier.getPortIdentifier(portDir + portName1);
        SerialPort sp1 = (SerialPort) si1.open("TestCase", 1000);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        InputStream is = sp1.getInputStream();

        sp1.addEventListener(event -> {
Debug.print("event: " + event);
            if (event.getEventType() == SerialPortEvent.DATA_AVAILABLE) {
                try {
Debug.print("available: " + is.available());
                    while (is.available() > 0) {
                        try {
                            int r = is.read();
                            if (r < 0) break;
                            baos.write((char) r);
                            System.out.print((char) r);
                        } catch (IOException e) {
Debug.print("EOF: " + e.getMessage());
                            break;
                        }
                    }

                    cdl.countDown();
                } catch (IOException e) {
                    Debug.printStackTrace(e);
                }
            }
        });
        sp1.notifyOnDataAvailable(true);

Debug.print("port2: " + portDir + portName2);
        CommPortIdentifier si2 = CommPortIdentifier.getPortIdentifier(portDir + portName2);
        SerialPort sp2 = (SerialPort) si2.open("TestCase", 1000);

        String string = "Hello World! from PureJavaComm %tT\n".formatted(System.currentTimeMillis());
        OutputStream os = sp2.getOutputStream();
Debug.print("os: " + os);
        for (char c : string.toCharArray()) {
            os.write(c);
        }
        os.flush();

Debug.print("wait for receiving");
        cdl.await();

        assertEquals(string, baos.toString());

        sp2.close();
        sp1.close();
    }

    @AfterAll
    static void tearDoen() throws Exception {
        Thread.sleep(1000);
    }
}
