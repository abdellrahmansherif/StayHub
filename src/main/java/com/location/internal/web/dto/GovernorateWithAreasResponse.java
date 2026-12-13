package com.location.internal.web.dto;

import java.util.List;

public record GovernorateWithAreasResponse(
        Long id,
        String name,
        List<AreaResponse>areas
) {
}
