package org.slr.TrainParcelAdvisorSL.models.response.login;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.UserRole;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDto {
    private String token;
    private String refreshToken;
    private String userName;
    private String email;
    private String phoneNumber;
    private UserRole role;
    private String station;
}
