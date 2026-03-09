package org.slr.TrainParcelAdvisorSL.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Role extends BaseEntity {

    @Id
    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> permissions;

    private String displayName;
}
