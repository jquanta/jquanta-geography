package jquanta.geography.elections;

import jquanta.common.maps.GeoPlace;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ParliamentTest {

    @Test
    public void testTwoFilesTogether() {
        assertEquals(List.of(new Parliament("Lakeland", new GeoPlace(10, 20), 1_000, ElectoralSystem.LIST, 2023),
                        new Parliament("Hill Islands", new GeoPlace(-5.5, 179.5), 25, ElectoralSystem.RANKED, 2021)),
                Parliament.fromResources("/elections/middles.csv", "/elections/systems.csv"));
    }

    @Test
    public void testACountryInOnlyOneFile() {
        assertThrows(IllegalArgumentException.class,
                () -> Parliament.fromResources("/elections/middles.csv", "/elections/one_system.csv"));
        assertThrows(IllegalArgumentException.class,
                () -> Parliament.fromResources("/elections/one_middle.csv", "/elections/systems.csv"));
    }

    @Test
    public void testNobodyLivesThere() {
        assertThrows(IllegalArgumentException.class,
                () -> new Parliament("Nowhere", new GeoPlace(0, 0), 0, ElectoralSystem.LIST, 2023));
    }

    @Test
    public void testEverySystemHasItsOwnDescription() {
        assertEquals(ElectoralSystem.values().length,
                Arrays.stream(ElectoralSystem.values()).map(ElectoralSystem::description).distinct().count());
    }
}
