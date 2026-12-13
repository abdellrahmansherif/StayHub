package com.listing.internal.ListingAdminReview.domain;


import com.listing.internal.domain.Listing;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Fetch;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "listing_reviews",
        indexes = @Index(name = "idx_listing_reviews_listing_id", columnList = "listing_id"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class ListingReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

// one list can have many reviews (rejected ,needsChanges)
// --> @ManyToOne(optional = false)-- false means this relation  necessary
//fetch.lazy --> مش بحمل كل حجاة فالميموري بحمل بس عند الحاجة --the opposite.Eager
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "listing_id" ,nullable = false)
    private Listing listing;

    @Column(name = "adminID",nullable = false,updatable = false)
    private UUID adminID;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision",nullable = false)
    private ListingReviewDecision decision;

    @Column(name = "reason",length = 250)
    private String reason;

    @Column(name = "admin_notes",columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "reviewed_at",nullable = false,updatable = false)
    private Instant reviewedAt;
}
