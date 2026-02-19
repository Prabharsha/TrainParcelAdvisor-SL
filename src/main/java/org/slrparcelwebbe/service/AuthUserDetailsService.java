package org.slrparcelwebbe.service;

import lombok.AllArgsConstructor;
import org.slrparcelwebbe.config.AuthUser;
import org.slrparcelwebbe.entities.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthUserDetailsService implements UserDetailsService {

    private final OAuthService authService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User ibUser;
        try {
            ibUser = authService.getUserByUsername(username);
            if(ibUser == null) {
                throw new UsernameNotFoundException("User " + username + " was not found in the database");
            }

            // Log user details for debugging
            System.out.println("Loading user: " + username);
            System.out.println("User role: " + (ibUser.getRole() != null ? ibUser.getRole().name() : "null"));
            System.out.println("Granted authorities: " + ibUser.getGrantedAuthoritiesList());

            return new AuthUser(ibUser);

        } catch (Exception e) {
            System.out.println("Error loading user: " + e.getMessage());
            e.printStackTrace();
            throw new UsernameNotFoundException("User " + username + " was not found in the database");
        }
    }
}
