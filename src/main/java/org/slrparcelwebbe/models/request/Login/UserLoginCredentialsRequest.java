package org.slrparcelwebbe.models.request.Login;

import lombok.*;

@Setter
@Getter
public class UserLoginCredentialsRequest {
    private String username;
    private String password;
    private String station;
}
