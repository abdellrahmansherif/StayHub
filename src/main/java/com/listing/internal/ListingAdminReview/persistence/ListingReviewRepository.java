package com.listing.internal.ListingAdminReview.persistence;

import com.listing.internal.ListingAdminReview.domain.ListingReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingReviewRepository extends JpaRepository<ListingReview, Long> {
    List<ListingReview> findAllByListingIdOrderByReviewedAtDesc(Long listingId);

}
