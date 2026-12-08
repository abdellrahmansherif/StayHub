package com.location.api;


import com.location.internal.application.hhhhhhh;
import com.location.internal.web.dto.AreaDetails;

public interface LocationFacade  {
    boolean existsByAreaId(Long areaId);

    AreaDetails getAreaDetails(Long areaId);
}
