package io.github.raulrezende09.groundstation.api.dto;

import io.github.raulrezende09.groundstation.exception.InvalidStationException;
import io.github.raulrezende09.groundstation.propagation.Station;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StationRequestTest {

    @Test
    void validRequestBecomesAStation() {
        StationRequest request = new StationRequest("Sao Paulo", -23.5505, -46.6333, 760.0);

        assertEquals(new Station("Sao Paulo", -23.5505, -46.6333, 760.0), request.toStation());
    }

    @Test
    void missingFieldIsRejected() {
        StationRequest request = new StationRequest("Sao Paulo", null, -46.6333, 760.0);

        assertThrows(InvalidStationException.class, request::toStation);
    }

    @Test
    void outOfRangeLatitudeIsRejected() {
        StationRequest request = new StationRequest("Sao Paulo", 95.0, -46.6333, 760.0);

        assertThrows(InvalidStationException.class, request::toStation);
    }

    @Test
    void tooLongNameIsRejected() {
        StationRequest request = new StationRequest("x".repeat(61), -23.5505, -46.6333, 760.0);

        assertThrows(InvalidStationException.class, request::toStation);
    }
}