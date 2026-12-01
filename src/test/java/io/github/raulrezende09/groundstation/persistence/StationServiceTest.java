package io.github.raulrezende09.groundstation.persistence;

import io.github.raulrezende09.groundstation.propagation.Station;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// The properties below beat any SPRING_DATASOURCE_* environment variable, so this
// test can never touch the real database, even if the variables are set.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:stationtest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class StationServiceTest {

    @Autowired
    private StationService service;

    @Autowired
    private StationRepository repository;

    @BeforeEach
    void cleanTable() {
        repository.deleteAll();
    }

    @Test
    void findIsEmptyWhenNothingWasSaved() {
        assertTrue(service.find().isEmpty());
    }

    @Test
    void savedStationCanBeReadBack() {
        Station station = new Station("Sao Paulo", -23.5505, -46.6333, 760.0);

        service.save(station);

        assertEquals(station, service.find().orElseThrow());
    }

    @Test
    void savingTwiceKeepsASingleRowWithTheLatestValues() {
        service.save(new Station("First", -23.5505, -46.6333, 760.0));
        Station second = new Station("Second", -22.9068, -43.1729, 10.0);

        service.save(second);

        assertEquals(1, repository.count());
        assertEquals(second, service.find().orElseThrow());
    }
}