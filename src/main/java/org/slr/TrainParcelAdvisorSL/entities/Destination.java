package org.slr.TrainParcelAdvisorSL.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "destination")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Destination extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double distanceMultiplier;

    private String description;

    @Column(nullable = false)
    private boolean active = true;
}
