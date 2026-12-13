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
@Table(name = "governorates",
        indexes = {
                @Index(
                        name = "idx_governorates_name",
                        columnList = "name"
                )
        })

public class Governorate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(
            name = "id",
            nullable = false,
            updatable = false
    )
    private Long id;

    @Size(max = 50)
    @Column(
            name = "name",
            length = 50
    )
    private String name;

    @Column(
            name = "boundary",
            columnDefinition = "geometry(MULTIPOLYGON, 4326)"
    )
    private MultiPolygon boundary;


}
