package com.location.internal.persistence;

import com.location.internal.domain.Governorate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GovernorateRepository extends JpaRepository<Governorate,Long> {

}
