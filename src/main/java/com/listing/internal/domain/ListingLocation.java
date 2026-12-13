package com.listing.internal.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "listing_locations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false, unique = true)
    private Listing listing;

    @Column(name = "area_id", nullable = false)
    private Long areaId;

    @Column(name = "latitude", nullable = false,
            precision = 9, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false,
            precision = 10, scale = 7)
    private BigDecimal longitude;
}
