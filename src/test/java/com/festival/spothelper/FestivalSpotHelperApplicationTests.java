package com.festival.spothelper;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "google.maps.api.key=test-key")
class FestivalSpotHelperApplicationTests {

    @Test
    void contextLoads() {
    }

}
