package com.festival.spothelper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FestivalSpotServiceTest {

    private final FestivalSpotService festivalSpotService = new FestivalSpotService();

    @Test
    void distanceIsZeroForSamePoint() {
        GeoPoint point = new GeoPoint(35.1280, 136.9050);

        double distanceMeters = festivalSpotService.getDistanceMeters(point, point);

        assertThat(distanceMeters).isZero();
    }

    @Test
    void distanceUsesHaversineFormula() {
        GeoPoint atsutaShrine = new GeoPoint(35.1278, 136.9105);
        GeoPoint shirotoriPark = new GeoPoint(35.1305, 136.8995);

        double distanceMeters = festivalSpotService.getDistanceMeters(atsutaShrine, shirotoriPark);

        assertThat(distanceMeters).isBetween(1_030.0, 1_070.0);
    }

    @Test
    void canCheckInWithinTwentyMeters() {
        FestivalSpot spot = festivalSpotService.findAll().getFirst();
        GeoPoint nearby = new GeoPoint(spot.lat(), spot.lng());

        assertThat(festivalSpotService.canCheckIn(nearby, spot)).isTrue();
    }

    @Test
    void cannotCheckInOutsideTwentyMeters() {
        FestivalSpot spot = festivalSpotService.findAll().getFirst();
        GeoPoint farAway = new GeoPoint(35.1280, 136.9050);

        assertThat(festivalSpotService.canCheckIn(farAway, spot)).isFalse();
    }
}
