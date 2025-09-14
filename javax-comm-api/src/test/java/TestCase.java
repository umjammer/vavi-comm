/*
 * Copyright (c) 2025 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

import java.util.NoSuchElementException;
import javax.comm.CommPortIdentifier;

import vavi.util.Debug;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * TestCase.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2025-09-10 nsano initial version <br>
 */
public class TestCase {

    @Test
    void test1() throws Exception {
        var e = assertThrows(NoSuchElementException.class, CommPortIdentifier::getPortIdentifiers);
Debug.print(e.getMessage());
    }
}
