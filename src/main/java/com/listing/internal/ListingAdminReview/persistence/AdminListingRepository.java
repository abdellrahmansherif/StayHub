package com.listing.internal.ListingAdminReview.persistence;

import com.listing.internal.domain.Listing;

import com.listing.internal.domain.ListingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AdminListingRepository extends JpaRepository<Listing, Long> {

    // Oldest submission first
List<Listing> findAllByStatusOrderBySubmittedAtAsc(ListingStatus status);

// stops two admins from deciding the same listing at once --> make lock on write operation
    // Query --> fist in fist out
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select l from Listing l where l.id = :id")
Optional<Listing> findForReviewById(@Param("id") Long id);

}
