package purejavacomm;

import java.io.File;
import javax.comm.CommPortIdentifier;
import javax.comm.NoSuchPortException;

import vavi.util.properties.annotation.PropsEntity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * This test case tests how CommPortIdentifier handles free form port names.
 * Serial ports are notorious for not being able to enumerate reliably, so an
 * application that allows a user to select a serial port will always have to
 * provide a free-form entry to provide the serial device name.
 * <p>
 * The API that takes this device name and returns an identifier is
 * {@link CommPortIdentifier#getPortIdentifier(String)}.
 */
@PropsEntity(url = "file:local.properties")
class TestFreeFormPortIdentifiers extends TestBase {

    @Test
    public void testMissingPortInCommPortIdentifier() throws Exception {
        begin("TestMissingPort"); //  - getPortIdentifier on missing port

        // Must throw NoSuchPortException

        assertThrows(NoSuchPortException.class, () ->  {
            CommPortIdentifier.getPortIdentifier("blablub");
        }, "Got an identifier for non-exisiting path");

        finishedOK();
    }

    @Test
    public void testDevicePathInCommPortIdentifier() throws Exception {
        begin("TestDevicePath "); // - getPortIdentifier on device path");

        // Must return an identifier

        assertThrows(NoSuchPortException.class, () ->  {
            CommPortIdentifier.getPortIdentifier("/dev/ttys100000");
        }, "Couldn't obtain identifier for device path");

        finishedOK();
    }

    @Test
    public void testDevicePathToInvalidTTYInCommPortIdentifier() throws Exception {
        begin("TestDevicePathToInvalidTTY");// - getPortIdentifier on invalid device");

        // Must throw NoSuchPortException

        File tempFile = File.createTempFile("pjc", null);
        tempFile.deleteOnExit();

        assertThrows(NoSuchPortException.class, () -> {
            CommPortIdentifier.getPortIdentifier(tempFile.getAbsolutePath());
        }, "Got an identifier for an invalid device");

        finishedOK();
    }
}
