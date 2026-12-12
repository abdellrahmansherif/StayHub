package com.location.internal.web;

import com.common.GlobalExceptionHandler;
import com.location.internal.application.LocationService;
import com.location.internal.exception.AreaNotFoundException;
import com.location.internal.exception.GovernorateNotFoundException;
import com.location.internal.web.dto.AreaResponse;
import com.location.internal.web.dto.GovernorateResponse;
import com.location.internal.web.dto.GovernorateWithAreasResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LocationControllerTest {

    @Mock
    private LocationService locationService;

    @InjectMocks
    private LocationController locationController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(locationController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /locations/governorates returns 200 and list of governorates")
    void getGovernorates() throws Exception {
        when(locationService.getGovernorates()).thenReturn(List.of(
                new GovernorateResponse(1L, "Cairo"),
                new GovernorateResponse(2L, "Giza")
        ));

        mockMvc.perform(get("/locations/governorates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Cairo"))
                .andExpect(jsonPath("$[1].name").value("Giza"));
    }

    @Test
    @DisplayName("GET /locations/governorates/{id} returns 200 when found")
    void getGovernorate() throws Exception {
        when(locationService.getGovernorate(1L)).thenReturn(new GovernorateResponse(1L, "Cairo"));

        mockMvc.perform(get("/locations/governorates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Cairo"));
    }

    @Test
    @DisplayName("GET /locations/governorates/{id} returns 404 when not found")
    void getGovernorateNotFound() throws Exception {
        when(locationService.getGovernorate(99L)).thenThrow(new GovernorateNotFoundException());

        mockMvc.perform(get("/locations/governorates/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /locations/areas/{id} returns 200 when found")
    void getArea() throws Exception {
        when(locationService.getArea(10L)).thenReturn(new AreaResponse(10L, "Maadi"));

        mockMvc.perform(get("/locations/areas/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Maadi"));
    }

    @Test
    @DisplayName("GET /locations/areas/{id} returns 404 when not found")
    void getAreaNotFound() throws Exception {
        when(locationService.getArea(999L)).thenThrow(new AreaNotFoundException());

        mockMvc.perform(get("/locations/areas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /locations/governorates/{id}/areas returns 200 with areas")
    void getGovernorateWithAreas() throws Exception {
        when(locationService.getGovernorateWithAreas(1L)).thenReturn(
                new GovernorateWithAreasResponse(1L, "Cairo", List.of(new AreaResponse(10L, "Maadi")))
        );

        mockMvc.perform(get("/locations/governorates/1/areas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Cairo"))
                .andExpect(jsonPath("$.areas[0].name").value("Maadi"));
    }
}
