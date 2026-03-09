package org.slr.TrainParcelAdvisorSL.models.request.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginCredentialsRequest {
    private String username;
    private String password;
}
