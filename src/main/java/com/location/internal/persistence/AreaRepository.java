package com.location.internal.persistence;

import com.location.internal.domain.Area;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AreaRepository extends JpaRepository<Area,Long> {
    List<Area> findAllByGovernorate_Id(Long id);
}
