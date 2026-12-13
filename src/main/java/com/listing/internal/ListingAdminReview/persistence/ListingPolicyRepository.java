package com.listing.internal.ListingAdminReview.persistence;

import com.listing.internal.domain.ListingPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ListingPolicyRepository extends JpaRepository<ListingPolicy, Long> {
    Optional<ListingPolicy> findByListingId(Long listingId);
}
