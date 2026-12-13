package com.listing.internal.persistence;

import com.listing.internal.domain.ListingImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ListingImageRepository
        extends JpaRepository<ListingImage, Long> {

    List<ListingImage> findAllByListingIdOrderBySortOrderAsc(
            Long listingId
    );

    Optional<ListingImage> findByIdAndListingId(
            Long imageId,
            Long listingId
    );

    Optional<ListingImage> findFirstByListingIdOrderBySortOrderAsc(
            Long listingId
    );

    boolean existsByListingId(Long listingId);
}
