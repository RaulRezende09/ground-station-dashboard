package io.github.raulrezende09.groundstation.persistence;

import io.github.raulrezende09.groundstation.propagation.Station;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "station")
public class StationEntity {

    @Id
    private Long id;

    @Column(name = "name", nullable = false, length = 60)
    private String name;

    @Column(name = "latitude_deg", nullable = false)
    private double latitudeDeg;

    @Column(name = "longitude_deg", nullable = false)
    private double longitudeDeg;

    @Column(name = "altitude_m", nullable = false)
    private double altitudeM;

    // Required by JPA
    protected StationEntity() {
    }

    public StationEntity(Long id, Station station) {
        this.id = id;
        this.name = station.name();
        this.latitudeDeg = station.latitudeDeg();
        this.longitudeDeg = station.longitudeDeg();
        this.altitudeM = station.altitudeM();
    }

    public Station toStation() {
        return new Station(name, latitudeDeg, longitudeDeg, altitudeM);
    }
}