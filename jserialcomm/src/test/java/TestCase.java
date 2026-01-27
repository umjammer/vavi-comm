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

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;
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

        String string = "Hello World! from JSerialComm %tT\n".formatted(System.currentTimeMillis());
        OutputStream os = sp1.getOutputStream();
        for (char c : string.toCharArray()) {
            os.write(c);
        }

Debug.print("port2: " + portDir + portName2);
        SerialPort sp2 = SerialPort.getCommPort(portDir + portName2);
        sp2.openPort();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        InputStream is = sp2.getInputStream();
        while (true) {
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

        assertEquals(string, baos.toString());

        sp2.closePort();
        sp1.closePort();
    }

    @Test
    @DisplayName("raw event api")
    @EnabledIfSystemProperty(named = "vavi.test", matches = "ide")
    void test2() throws Exception {
        for (SerialPort serialPort : SerialPort.getCommPorts()) {
            System.err.println(serialPort.getSystemPortPath());
        }

        CountDownLatch cdl = new CountDownLatch(1);

Debug.print("port2: " + portDir + portName2);
        SerialPort sp2 = SerialPort.getCommPort(portDir + portName2);
        sp2.openPort();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        sp2.addDataListener(new SerialPortDataListener() {
            @Override
            public int getListeningEvents() {
                return SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
            }

            @Override
            public void serialEvent(SerialPortEvent event) {
                com.fazecast.jSerialComm.SerialPort sp = event.getSerialPort();
Debug.print("event: " + event + ", aveilable: " + sp.bytesAvailable() + ", type: " + event.getEventType());

                InputStream is = sp.getInputStream();
                while (true) {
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
            }
        });

Debug.print("port1: " + portDir + portName1);
        SerialPort sp1 = SerialPort.getCommPort(portDir + portName1);
        sp1.openPort();

        String string = "Hello World! from JSerialComm %tT\n".formatted(System.currentTimeMillis());
        OutputStream os = sp1.getOutputStream();
        for (char c : string.toCharArray()) {
            os.write(c);
        }
        os.flush();

Debug.print("wait for receiving");
        cdl.await();

        assertEquals(string, baos.toString());

        sp2.closePort();
        sp1.closePort();
    }

    @AfterAll
    static void tearDoen() throws Exception {
        Thread.sleep(1000);
    }
}
