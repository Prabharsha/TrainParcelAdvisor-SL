package org.slrparcelwebbe.config;

import org.slrparcelwebbe.entities.User;
import org.slrparcelwebbe.enums.UserRole;
import java.io.Serial;

public class AuthUser extends org.springframework.security.core.userdetails.User {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UserRole role;

    public AuthUser(User user) {
        super(user.getUsername(), user.getPassword(), user.getGrantedAuthoritiesList());
        this.role = user.getRole();
    }

    public UserRole getRole() {
        return role;
    }
}
