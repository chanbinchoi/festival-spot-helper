package com.festival.spothelper;

public record FestivalSpot(
        int id,
        String category,
        String name,
        String description,
        double lat,
        double lng,
        String emoji
) {
    public GeoPoint position() {
        return new GeoPoint(lat, lng);
    }
}
