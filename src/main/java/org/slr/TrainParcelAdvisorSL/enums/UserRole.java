package org.slr.TrainParcelAdvisorSL.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
    ADMIN("ROLE_ADMIN"),
    STATION_MASTER("ROLE_STATION_MASTER"),
    CUSTOMER("ROLE_CUSTOMER");

    private final String role;
}
