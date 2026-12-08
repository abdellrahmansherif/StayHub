
package com.location.internal.application;

import com.location.internal.exception.AreaNotFoundException;
import com.location.internal.exception.GovernorateNotFoundException;
import com.location.internal.persistence.AreaRepository;
import com.location.internal.persistence.GovernorateRepository;
import com.location.internal.web.dto.AreaResponse;
import com.location.internal.web.dto.GovernorateResponse;
import com.location.internal.web.dto.GovernorateWithAreasResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class LocationService {

    private final GovernorateRepository governorateRepository;
    private final AreaRepository areaRepository;

    public List<GovernorateResponse> getGovernorates() {
        return governorateRepository.findAll()
                .stream()
                .map(governorate -> new GovernorateResponse(
                        governorate.getId(),
                        governorate.getName()
                ))
                .toList();
    }

    public GovernorateResponse getGovernorate(Long id) {
        return governorateRepository.findById(id)
                .map(governorate -> new GovernorateResponse(
                        governorate.getId(),
                        governorate.getName()
                ))
                .orElseThrow(GovernorateNotFoundException::new);
    }

    public AreaResponse getArea(Long id) {
        return areaRepository.findById(id)
                .map(area -> new AreaResponse(
                        area.getId(),
                        area.getName()
                ))
                .orElseThrow(AreaNotFoundException::new);
    }

    public GovernorateWithAreasResponse getGovernorateWithAreas(Long id) {

        var governorate = governorateRepository.findById(id)
                .orElseThrow(GovernorateNotFoundException::new);

        List<AreaResponse> areas = areaRepository.findAllByGovernorate_Id(id)
                .stream()
                .map(area -> new AreaResponse(
                        area.getId(),
                        area.getName()
                ))
                .toList();

        return new GovernorateWithAreasResponse(
                governorate.getId(),
                governorate.getName(),
                areas
        );
    }
}
