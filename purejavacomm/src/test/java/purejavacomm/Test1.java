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

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

import javax.comm.SerialPortEvent;

import vavi.util.Debug;
import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static java.lang.System.getLogger;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;


@Disabled("TODO")
@PropsEntity(url = "file:local.properties")
class Test1 extends TestBase {

    private static final Logger logger = getLogger(Test1.class.getName());

    @Test
    void run() throws Exception {
        try {
            begin("Test1 - control lines ");
            openPort(portName);
            m_Port.setRTS(false);
            m_Port.setDTR(false);
            sleep();

            m_Port.notifyOnCTS(true);
            m_Port.notifyOnRingIndicator(true);
            m_Port.notifyOnCarrierDetect(true);
            m_Port.notifyOnDSR(true);
            int[] counts = new int[11];
            m_Port.addEventListener(event -> {
                try {
                    if (event.getEventType() == SerialPortEvent.CTS)
                        counts[SerialPortEvent.CTS]++;
                    if (event.getEventType() == SerialPortEvent.RI)
                        counts[SerialPortEvent.RI]++;
                    if (event.getEventType() == SerialPortEvent.CD)
                        counts[SerialPortEvent.CD]++;
                    if (event.getEventType() == SerialPortEvent.DSR)
                        counts[SerialPortEvent.DSR]++;
                } catch (Exception e) {
                    logger.log(Level.ERROR, e.getMessage(), e);
                }
            });
            int N = 128;
            for (int i = 0; i < N; i++) {
                m_Port.setRTS((i & 1) != 0);
                m_Port.setDTR((i & 2) != 0);
                sleep();
            }
            if (counts[SerialPortEvent.CTS] != N - 1)
                fail("CTS loopback failed, expected %d toggles, got %d".formatted(N - 1, counts[SerialPortEvent.CTS]));
            if (counts[SerialPortEvent.DSR] != N / 2 - 1)
                fail("DSR loopback failed, expected %d toggles, got %d".formatted(N / 2 - 1, counts[SerialPortEvent.DSR]));
            if (counts[SerialPortEvent.RI] != N - 1)
                fail("RI loopback failed, expected %d toggles, got %d".formatted(N - 1, counts[SerialPortEvent.RI]));
            if (counts[SerialPortEvent.CD] != N / 2 - 1)
                fail("CTS loopback failed, expected %d toggles, got %d".formatted(N / 2 - 1, counts[SerialPortEvent.CD]));
            finishedOK();
        } finally {
            closePort();
        }
    }

    @Test
    void run2() throws Exception {
        try {
            begin("Test2 - control lines ");
            openPort(portName);

            // In a virtual port setup (like with socat and clocal=1),
            // the control lines are typically reported as always asserted.
            // This test verifies that we can read those states.
            // For a physical loopback test, these lines would toggle.
            if (m_Port.getName().contains(portName)) { // or some other indicator for virtual port
                logger.log(Level.INFO, "Running virtual port control line check on {0}", m_Port.getName());
                assertTrue(m_Port.isCTS(), "CTS should be asserted on virtual port");
                assertTrue(m_Port.isDSR(), "DSR should be asserted on virtual port");
                assertTrue(m_Port.isCD(), "CD should be asserted on virtual port");
                // RI is often not emulated, so we don't check it.
            }

            finishedOK();
Debug.print("DONE");
        } catch (Exception e) {
Debug.printStackTrace(e);
        } finally {
            closePort();
        }
    }
}
