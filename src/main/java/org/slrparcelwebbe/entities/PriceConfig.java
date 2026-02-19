package org.slrparcelwebbe.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "price_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceConfig extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private double baseRate;
    
    @Column(nullable = false)
    private double perKgRate;
    
    private String description;
    
    @Column(nullable = false)
    private boolean active = true;
} 