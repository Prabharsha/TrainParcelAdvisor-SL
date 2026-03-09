package org.slr.TrainParcelAdvisorSL.models.request.signup;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignUpRequest {
    private String username;
    private String password;
    private String email;
    private String fullName;
    private String nic;
    private String mobileNumber;
    private String role;
    private String station;
}
