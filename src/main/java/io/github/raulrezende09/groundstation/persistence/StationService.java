package io.github.raulrezende09.groundstation.persistence;

import io.github.raulrezende09.groundstation.propagation.Station;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class StationService {

    // The table holds a single row: the saved station of this demo.
    private static final long SINGLE_ROW_ID = 1L;

    private final StationRepository repository;

    public StationService(StationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Optional<Station> find() {
        return repository.findById(SINGLE_ROW_ID).map(StationEntity::toStation);
    }

    @Transactional
    public Station save(Station station) {
        StationEntity saved = repository.save(new StationEntity(SINGLE_ROW_ID, station));
        return saved.toStation();
    }
}