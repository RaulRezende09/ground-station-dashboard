package io.github.raulrezende09.groundstation.api.dto;

import io.github.raulrezende09.groundstation.exception.InvalidStationException;
import io.github.raulrezende09.groundstation.propagation.Station;

public record StationRequest(String name, Double latitudeDeg, Double longitudeDeg, Double altitudeM) {

    public Station toStation() {
        if (latitudeDeg == null || longitudeDeg == null || altitudeM == null) {
            throw new InvalidStationException("Latitude, longitude and altitude are required");
        }
        return new Station(name, latitudeDeg, longitudeDeg, altitudeM);
    }
}