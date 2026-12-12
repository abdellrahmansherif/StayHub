package com.listing.internal.persistence;

import com.listing.internal.domain.ListingPricing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ListingPricingRepository
        extends JpaRepository<ListingPricing, Long> {

    Optional<ListingPricing> findByListingId(Long listingId);

    boolean existsByListingId(Long listingId);
}