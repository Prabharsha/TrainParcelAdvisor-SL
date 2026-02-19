package org.slrparcelwebbe.models.request.SignUp;

import lombok.Getter;
import lombok.Setter;
import org.slrparcelwebbe.enums.UserRole;

@Getter
@Setter
public class SignUpRequest {
    private String username;
    private String fullName;
    private String email;
    private String password;
    private String nic;
    private String mobileNumber;
    private String station;
    private UserRole role;
}
