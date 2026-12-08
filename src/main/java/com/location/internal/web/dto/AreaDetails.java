package com.location.internal.web.dto;

public record AreaDetails(
        Long id,
        String name,
        Long governorateId,
        String governorateName
) {}
