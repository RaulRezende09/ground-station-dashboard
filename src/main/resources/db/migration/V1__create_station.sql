CREATE TABLE station (
                         id            BIGINT           PRIMARY KEY,
                         name          VARCHAR(60)      NOT NULL,
                         latitude_deg  DOUBLE PRECISION NOT NULL,
                         longitude_deg DOUBLE PRECISION NOT NULL,
                         altitude_m    DOUBLE PRECISION NOT NULL,

                         CONSTRAINT station_single_row CHECK (id = 1),
                         CONSTRAINT station_latitude_range CHECK (latitude_deg BETWEEN -90 AND 90),
                         CONSTRAINT station_longitude_range CHECK (longitude_deg BETWEEN -180 AND 180),
                         CONSTRAINT station_altitude_range CHECK (altitude_m BETWEEN -500 AND 9000)
);