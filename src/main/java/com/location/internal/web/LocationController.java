
package com.location.internal.web;

import com.location.internal.application.LocationService;
import com.location.internal.web.dto.AreaResponse;
import com.location.internal.web.dto.GovernorateResponse;
import com.location.internal.web.dto.GovernorateWithAreasResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;

    @GetMapping("/governorates")
    public ResponseEntity<List<GovernorateResponse>> getGovernorates() {
        return ResponseEntity.ok(
                locationService.getGovernorates()
        );
    }

    @GetMapping("/governorates/{id}")
    public ResponseEntity<GovernorateResponse> getGovernorate(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                locationService.getGovernorate(id)
        );
    }

    @GetMapping("/areas/{id}")
    public ResponseEntity<AreaResponse> getArea(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                locationService.getArea(id)
        );
    }

    @GetMapping("/governorates/{id}/areas")
    public ResponseEntity<GovernorateWithAreasResponse> getGovernorateWithAreas(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                locationService.getGovernorateWithAreas(id)
        );
    }
}
