/*
 * Copyright (c) 2011, Kustaa Nyholm / SpareTimeLabs
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or other
 * materials provided with the distribution.
 *
 * Neither the name of the Kustaa Nyholm or SpareTimeLabs nor the names of its
 * contributors may be used to endorse or promote products derived from this software
 * without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA,
 * OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY
 * OF SUCH DAMAGE.
 */

package purejavacomm;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.comm.CommPortIdentifier;
import javax.comm.NoSuchPortException;
import javax.comm.SerialPort;

import vavi.util.Debug;
import vavi.util.properties.annotation.Property;
import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static java.lang.System.getLogger;
import static org.junit.jupiter.api.Assertions.fail;


class TestBase {

    private static final Logger logger = getLogger(TestBase.class.getName());

    static boolean localPropertiesExists() {
logger.log(Level.DEBUG, Files.exists(Paths.get("local.properties")) + ", " + System.getProperty("user.dir"));
        return Files.exists(Paths.get("local.properties"));
    }

    @Property
    String portDir;

    @Property
    String portName;

    @Property
    String portNamePattern;

    public static final String APPLICATION_NAME = "PureJavaCommTestSuite";

    protected static volatile SerialPort m_Port;
    private static volatile long m_T0;
    protected static volatile OutputStream m_Out;
    protected static volatile InputStream m_In;
    protected static final int[] m_SyncSema4 = {0};
    protected static int m_Tab;
    protected static int m_Progress;

    @BeforeAll
    protected static void setup() {
        System.setProperty("javax.comm.CommDriver", "purejavacomm.PureJavaCommDriver");

        //jtermios.JTermios.JTermiosLogging.setLogMask(255);
        // System.setProperty("purejavacomm.usepoll", "true");
        // System.setProperty("purejavacomm.rawreadmode", "true");

//        CommPortIdentifier.addPortName();
    }

    @BeforeEach
    protected void before() throws Exception {
        if (localPropertiesExists()) {
            PropsEntity.Util.bind(this);
        }

        System.setProperty("purejavacomm.device.dir", portDir);
        System.setProperty("purejavacomm.portnamepattern", portNamePattern);
    }

    protected static void sync(int N) throws InterruptedException {
        synchronized (m_SyncSema4) {
            m_SyncSema4[0]++;
            if (m_SyncSema4[0] < N) {
                m_SyncSema4.wait();
            } else {
                m_SyncSema4[0] = 0;
                m_SyncSema4.notifyAll();
            }
        }
    }

    protected void openPort() throws Exception {
        openPort(portName);
    }

    static protected void openPort(String portName) throws Exception {
        try {
            CommPortIdentifier portid = CommPortIdentifier.getPortIdentifier(portName);
            m_Port = (SerialPort) portid.open(APPLICATION_NAME, 1000);
            m_Out = m_Port.getOutputStream();
            m_In = m_Port.getInputStream();
Debug.print("m_In: " + m_In);
            drain(m_In);
        } catch (NoSuchPortException e) {
            fail("could no open port '%s'".formatted(portName));
        }
    }

    static protected void closePort() {
        if (m_Port != null) {
            try {
                m_Out.flush();
                m_Port.close();
            } catch (IOException e) {
                logger.log(Level.ERROR, e.getMessage(), e);
            } finally {
                m_Port = null;
            }
        }
    }

    static protected void drain(InputStream ins) throws Exception {
        sleep(100);
        int n;
        while ((n = ins.available()) > 0) {
            for (int i = 0; i < n; ++i)
                ins.read();
            sleep(100);
        }
    }

    static void begin(String name) {
        System.out.printf("%-46s", name);
        m_Tab = 46;
        m_T0 = System.currentTimeMillis();
        m_Progress = 0;
    }

    /**
     * Sleep a short amount of time to allow hardware feedback, which isn't
     * instant
     */
    static protected void sleep() throws InterruptedException {
        sleep(40);
    }

    static protected void sleep(int t) throws InterruptedException {
        int m = 1000;
        while (t > 0) {
            Thread.sleep(t > m ? m : t);
            t -= m;
            while ((System.currentTimeMillis() - m_T0) / m > m_Progress) {
                System.out.print(".");
                m_Tab--;
                m_Progress++;
            }
        }
    }

//    static void fail(String format, Object... args) throws TestFailedException {
//        System.out.println(" FAILED");
//        System.out.println("------------------------------------------------------------");
//        System.out.printf(format, args);
//        System.out.println();
//        System.out.println("------------------------------------------------------------");
//        throw new TestFailedException();
//    }

    static void finishedOK() {
        finishedOK("");
    }

    static void finishedOK(String format, Object... args) {
        for (int i = 0; i < m_Tab; i++)
            System.out.print(".");
        System.out.printf(" OK " + format, args);
        System.out.println();
    }
}
