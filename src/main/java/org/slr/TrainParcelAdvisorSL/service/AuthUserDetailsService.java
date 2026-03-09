package org.slr.TrainParcelAdvisorSL.service;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.config.AuthUser;
import org.slr.TrainParcelAdvisorSL.entities.User;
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
        User user;
        try {
            user = authService.getUserByUsername(username);
            if (user == null) {
                throw new UsernameNotFoundException("User " + username + " was not found in the database");
            }
            return new AuthUser(user);
        } catch (Exception e) {
            throw new UsernameNotFoundException("User " + username + " was not found in the database");
        }
    }
}
