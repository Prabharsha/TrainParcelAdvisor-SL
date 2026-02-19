package org.slrparcelwebbe.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "parcel_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelType extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private double multiplier;
    
    private String description;
    
    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}