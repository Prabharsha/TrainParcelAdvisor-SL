package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.models.response.login.LoginResponseDto;
import org.slr.TrainParcelAdvisorSL.enums.UserRole;
import org.springframework.stereotype.Component;

@Component
public class CustomObjectMapper {

    public LoginResponseDto loginResponseDto(String token, String refreshToken, String username,
                                              String email, String phoneNumber, UserRole role, String station) {
        return LoginResponseDto.builder()
                .token(token)
                .refreshToken(refreshToken)
                .userName(username)
                .email(email)
                .phoneNumber(phoneNumber)
                .role(role)
                .station(station)
                .build();
    }
}
