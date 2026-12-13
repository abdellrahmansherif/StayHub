package com.listing.internal.domain;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "listing_pricing")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false, unique = true)
    private Listing listing;

    @Column(name = "nightly_price",
            precision = 10,
            scale = 2,
            nullable = false)
    private BigDecimal nightlyPrice;

    @Builder.Default
    @Column(name = "security_deposit",
            precision = 10,
            scale = 2,
            nullable = false)
    private BigDecimal securityDeposit = BigDecimal.ZERO;
}
