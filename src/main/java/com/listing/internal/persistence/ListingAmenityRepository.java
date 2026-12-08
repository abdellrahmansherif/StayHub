package com.listing.internal.persistence;

import com.listing.internal.domain.ListingAmenity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingAmenityRepository
        extends JpaRepository<ListingAmenity, Long> {

    List<ListingAmenity> findAllByListingId(Long listingId);

    void deleteAllByListingId(Long listingId);
}