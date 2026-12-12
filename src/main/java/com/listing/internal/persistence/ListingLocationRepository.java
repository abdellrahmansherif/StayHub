package com.listing.internal.persistence;


import com.listing.internal.domain.ListingLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ListingLocationRepository extends JpaRepository< ListingLocation,Long> {
    Optional<ListingLocation> findByListingId(long listingId);

    boolean existsByListingId(Long listingId);
}
