package io.github.raulrezende09.groundstation.api;

import io.github.raulrezende09.groundstation.api.dto.StationRequest;
import io.github.raulrezende09.groundstation.persistence.StationService;
import io.github.raulrezende09.groundstation.propagation.Station;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/station")
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping
    public ResponseEntity<Station> get() {
        return stationService.find()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PutMapping
    public Station put(@RequestBody StationRequest request) {
        return stationService.save(request.toStation());
    }
}