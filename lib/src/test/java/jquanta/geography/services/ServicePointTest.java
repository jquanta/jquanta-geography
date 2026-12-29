package jquanta.geography.services;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ServicePointTest {

    @Test
    public void testReadsAFile() {
        assertEquals(List.of("Mill", "Old Harbor"),
                ServicePoint.fromResource("/services/places.csv").stream().map(ServicePoint::name).toList());
        assertThrows(IllegalArgumentException.class, () -> ServicePoint.fromResource("/services/nothing.csv"));
    }
}
