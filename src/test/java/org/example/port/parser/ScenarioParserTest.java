package org.example.port.parser;

import junit.framework.TestCase;
import org.example.port.config.PortConfig;
import org.example.port.config.ShipConfig;

import java.util.List;

public class ScenarioParserTest extends TestCase {
    public void testPortParserReturnsIndependentConfigurations() {
        PortParser parser = new PortParser();
        PortConfig firstConfig = parser.parse(List.of("100", "5", "6", "90"));
        PortConfig secondConfig = parser.parse(List.of("20", "3", "2", "10"));

        assertEquals(new PortConfig(100, 5, 6, 90), firstConfig);
        assertEquals(new PortConfig(20, 3, 2, 10), secondConfig);
    }

    public void testShipParserPreservesEachShipConfiguration() {
        List<String> inputLines = List.of("100", "5", "6", "90",
                "10", "6", "7", "7", "12", "3", "2", "4");

        assertEquals(List.of(new ShipConfig(10, 6, 7, 7), new ShipConfig(12, 3, 2, 4)),
                new ShipParser().parse(inputLines));
    }

    public void testIncompletePortHeaderIsRejected() {
        try {
            new PortParser().parse(List.of("100", "5", "6"));
            fail("Expected an incomplete header to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("four parameters"));
        }
    }

    public void testIncompleteShipConfigurationIsRejected() {
        try {
            new ShipParser().parse(List.of("100", "5", "6", "90", "10", "6", "7"));
            fail("Expected an incomplete ship to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("four parameters"));
        }
    }

    public void testNonpositiveTransferLimitIsRejected() {
        try {
            new PortParser().parse(List.of("100", "0", "6", "90"));
            fail("Expected a nonpositive transfer limit to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("positive"));
        }
    }

    public void testImpossibleShipRequestIsRejected() {
        try {
            new ShipParser().parse(List.of("100", "5", "6", "90", "10", "6", "0", "7"));
            fail("Expected a request exceeding ship capacity to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Final container count"));
        }
    }
}
