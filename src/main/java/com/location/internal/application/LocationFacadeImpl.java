package com.location.internal.application;

import com.location.api.LocationFacade;
import com.location.internal.domain.Area;
import com.location.internal.exception.AreaNotFoundException;
import com.location.internal.persistence.AreaRepository;
import com.location.internal.web.dto.AreaDetails;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocationFacadeImpl implements LocationFacade {

    private final AreaRepository areaRepository;



    @Override
    public boolean existsByAreaId(Long areaId) {
        return areaRepository.existsById(areaId);
    }

    @Override
    public AreaDetails getAreaDetails(Long areaId) {

        Area area = areaRepository.findById(areaId)
                .orElseThrow(AreaNotFoundException::new);

        return new AreaDetails(
                area.getId(),
                area.getName(),
                area.getGovernorate().getId(),
                area.getGovernorate().getName()
        );
    }
}
