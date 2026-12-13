package com.listing.internal.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "listing_images")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(name = "public_id", nullable = false, unique = true)
    private String publicId;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Transient
    public boolean isCover() {
        return sortOrder != null && sortOrder == 1;
    }
}