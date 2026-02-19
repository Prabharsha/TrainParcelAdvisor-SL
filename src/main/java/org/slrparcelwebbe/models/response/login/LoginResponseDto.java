package org.slrparcelwebbe.models.response.login;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.slrparcelwebbe.enums.UserRole;

@Setter
@Getter
@Builder
public class LoginResponseDto {
    private String token;
    private String refreshToken;
    private String userName;
    private String phoneNumber;
    private String email;
    private UserRole role;
    private String station;
}
