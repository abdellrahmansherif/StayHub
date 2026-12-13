package com.listing.internal.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "listing_amenities",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"listing_id", "amenity_id"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingAmenity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "amenity_id", nullable = false)
    private Amenity amenity;
}
