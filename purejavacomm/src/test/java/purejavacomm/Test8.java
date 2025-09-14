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

import javax.comm.SerialPort;
import javax.comm.UnsupportedCommOperationException;

import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static javax.comm.SerialPort.DATABITS_5;
import static javax.comm.SerialPort.DATABITS_6;
import static javax.comm.SerialPort.DATABITS_7;
import static javax.comm.SerialPort.DATABITS_8;
import static javax.comm.SerialPort.PARITY_EVEN;
import static javax.comm.SerialPort.PARITY_MARK;
import static javax.comm.SerialPort.PARITY_NONE;
import static javax.comm.SerialPort.PARITY_ODD;
import static javax.comm.SerialPort.PARITY_SPACE;
import static javax.comm.SerialPort.STOPBITS_1;
import static javax.comm.SerialPort.STOPBITS_1_5;
import static javax.comm.SerialPort.STOPBITS_2;
import static org.junit.jupiter.api.Assertions.fail;


@Disabled("TODO")
@PropsEntity(url = "file:local.properties")
class Test8 extends TestBase {

    // To allow us to run this test with limited hardware, we use two sets of
    // tests. The limited set includes only 8 bits, 1 stop bit and none/even/odd
    // parity.
    private static final int[] LIMITED_PARITY = {PARITY_NONE, PARITY_ODD, PARITY_EVEN};
    private static final int[] LIMITED_STOPBITS = {STOPBITS_1};
    private static final int[] LIMITED_DATABITS = {DATABITS_8};
    private static final int[] LIMITED_DATAMASK = {0xFF};

    private static final int[] FULL_PARITY = {PARITY_NONE, PARITY_ODD, PARITY_EVEN, PARITY_MARK, PARITY_SPACE};
    private static final int[] FULL_STOPBITS = {STOPBITS_1, STOPBITS_1_5, STOPBITS_2};
    private static final int[] FULL_DATABITS = {DATABITS_8, DATABITS_7, DATABITS_6, DATABITS_5};
    private static final int[] FULL_DATAMASK = {0xFF, 0x7F, 0x3F, 0x1F};

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void run(boolean allModes) throws Exception {
        try {
            begin("Test8 - parity etc");
            openPort();
            int[] parity;
            int[] stopbits;
            int[] databits;
            int[] datamask;
            if (allModes) {
                parity = FULL_PARITY;
                stopbits = FULL_STOPBITS;
                databits = FULL_DATABITS;
                datamask = FULL_DATAMASK;
            } else {
                parity = LIMITED_PARITY;
                stopbits = LIMITED_STOPBITS;
                databits = LIMITED_DATABITS;
                datamask = LIMITED_DATAMASK;
            }
            System.out.println();
            int tn = 0;
            for (int j : parity) {
                for (int stopbit : stopbits) {
                    for (int dbi = 0; dbi < databits.length; dbi++) {

                        m_Port.enableReceiveTimeout(10000);
                        m_Port.enableReceiveThreshold(256);
                        try {
                            String db = switch (databits[dbi]) {
                                case SerialPort.DATABITS_5 -> "5";
                                case SerialPort.DATABITS_6 -> "6";
                                case SerialPort.DATABITS_7 -> "7";
                                case SerialPort.DATABITS_8 -> "8";
                                default -> "?";
                            };

                            String sb = switch (stopbit) {
                                case STOPBITS_1 -> "1";
                                case SerialPort.STOPBITS_1_5 -> "1.5";
                                case SerialPort.STOPBITS_2 -> "2";
                                default -> "?";
                            };

                            String pb = switch (j) {
                                case SerialPort.PARITY_EVEN -> "E";
                                case SerialPort.PARITY_ODD -> "O";
                                case SerialPort.PARITY_MARK -> "M";
                                case SerialPort.PARITY_SPACE -> "S";
                                case PARITY_NONE -> "N";
                                default -> "?";
                            };
                            tn++;
                            begin("Test8." + tn + " databits=" + db + " stopbits=" + sb + " parity=" + pb);
                            m_Port.setSerialPortParams(19200, databits[dbi], stopbit, j);
                            sleep(100);
                            byte[] sent = new byte[256];
                            byte[] rcvd = new byte[256];
                            // Send all 256 possible values, regardless of the bit count
                            for (int i = 0; i < 256; i++)
                                sent[i] = (byte) i;
                            m_Out = m_Port.getOutputStream();
                            m_In = m_Port.getInputStream();
                            long t0 = System.currentTimeMillis();
                            m_Out.write(sent);

                            int n = 0;
                            while ((n += m_In.read(rcvd, n, 256 - n)) < 256)
                                ;

                            if (n != sent.length)
                                fail("was expecting %d characters got %d".formatted(sent.length, n));
                            for (int i = 0; i < 256; ++i) {
                                if (i <= datamask[dbi]) {
                                    // These bytes must be transmitted unmodified
                                    if (rcvd[i] != sent[i])
                                        fail("failed: transmit '0x%02X' != receive'0x%02X'".formatted(sent[i], rcvd[i]));
                                } else {
                                    // If we send more bits than can be
                                    // transmitted, we expect the excessive bits
                                    // to be discarded
                                    if (databits[dbi] >= 7) { // no OS seems to really support 5/6 bits so we cannot test them
                                        int tx = sent[i] & datamask[dbi];
                                        if (rcvd[i] != tx) {
                                            fail("failed: transmit (excessive) '0x%02X' != receive'0x%02X'".formatted(tx, rcvd[i]));
                                        }
                                    }
                                }
                            }
                            if (n < 256)
                                fail("did not receive all 256 chars, got %d".formatted(n));
                            finishedOK();
                        } catch (UnsupportedCommOperationException e) {
                            finishedOK(" NOT SUPPORTED " + e.getMessage());
                        }
                        // sleep(1);
                    }
                }
            }
        } finally {
            closePort();
        }
    }
}
