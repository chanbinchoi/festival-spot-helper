package com.festival.spothelper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FestivalController {

    private final String googleMapsApiKey;

    public FestivalController(@Value("${google.maps.api.key}") String googleMapsApiKey) {
        this.googleMapsApiKey = googleMapsApiKey;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("googleMapsApiKey", googleMapsApiKey);
        return "index";
    }
}
