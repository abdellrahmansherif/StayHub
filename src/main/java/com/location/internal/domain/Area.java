package com.location.internal.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.locationtech.jts.geom.MultiPolygon;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "areas",
        indexes = {

                // Foreign Key Index
                @Index(
                        name = "idx_areas_governorate_id",
                        columnList = "governorate_id"
                ),

                // Name Index
                @Index(
                        name = "idx_areas_name",
                        columnList = "name"
                )
        }
)
public class Area {
    // Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(
            name = "id",
            nullable = false,
            updatable = false
    )
    private Long id;


    // Many Areas belong to One Governorate
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "governorate_id",
            foreignKey = @ForeignKey(
                    name = "fk_areas_governates"
            )
    )
    private Governorate governorate;


    // Area Name
    @Size(max = 100)
    @Column(
            name = "name",
            length = 100
    )
    private String name;


    // Area Boundary (PostGIS)
    @Column(
            name = "boundary",
            columnDefinition = "geometry(MULTIPOLYGON, 4326)"
    )
    private MultiPolygon boundary;
}
