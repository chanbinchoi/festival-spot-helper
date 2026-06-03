package com.festival.spothelper;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FestivalSpotApiController {

    private final FestivalSpotService festivalSpotService;

    public FestivalSpotApiController(FestivalSpotService festivalSpotService) {
        this.festivalSpotService = festivalSpotService;
    }

    @GetMapping("/api/spots")
    public List<FestivalSpot> spots() {
        return festivalSpotService.findAll();
    }
}
