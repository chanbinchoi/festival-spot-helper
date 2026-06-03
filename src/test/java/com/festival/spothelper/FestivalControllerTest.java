package com.festival.spothelper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "google.maps.api.key=test-key")
class FestivalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rendersIndexTemplateWithGoogleMapsApiKey() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("googleMapsApiKey", "test-key"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/css/app.css")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/js/app.js")));
    }

    @Test
    void returnsFestivalSpotsAsJson() throws Exception {
        mockMvc.perform(get("/api/spots"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$", hasSize(15)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].category").value("event"))
                .andExpect(jsonPath("$[0].name").value("🎇 花火鑑賞メインエリア (白鳥公園)"))
                .andExpect(jsonPath("$[0].description").value("白鳥公園から花火をゆったり眺められるメイン鑑賞エリアです。"))
                .andExpect(jsonPath("$[0].lat").value(35.1305))
                .andExpect(jsonPath("$[0].lng").value(136.8995))
                .andExpect(jsonPath("$[0].emoji").value("🎇"));
    }
}
