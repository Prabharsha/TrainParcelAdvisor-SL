package org.slr.TrainParcelAdvisorSL.entities;

import jakarta.persistence.*;
import lombok.*;
import org.slr.TrainParcelAdvisorSL.enums.UserRole;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Builder.Default
    private String userId = UUID.randomUUID().toString();
    private String username;
    @Column(unique = true)
    private String email;
    private String nic;
    private String mobileNumber;
    private String password;
    private String fullName;
    private String station;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> roles;
    private String userStatus;
    @Builder.Default
    private int failedLoginAttempts = 0;
    @Transient
    private Collection<GrantedAuthority> grantedAuthoritiesList = new ArrayList<>();
}
