package org.slrparcelwebbe.service.impl;

import lombok.AllArgsConstructor;
import org.slrparcelwebbe.entities.User;
import org.slrparcelwebbe.entities.Role;
import org.slrparcelwebbe.enums.UserRole;
import org.slrparcelwebbe.repository.IbRoleRepository;
import org.slrparcelwebbe.repository.UserRepository;
import org.slrparcelwebbe.service.OAuthService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class OAuthServiceImpl implements OAuthService {

    private final UserRepository userRepository;
    private final IbRoleRepository ibRoleRepository;

    @Override
    public User getUserByUsername(String username) {
        Collection<GrantedAuthority> grantedAuthoritiesList = new ArrayList<>();
        List<User> list = userRepository.findAllByUsername(username);

        if (!list.isEmpty()) {
            final User user = list.getFirst();

            // Handle roles from the roles list
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                String primaryRoleId = user.getRoles().get(0); // Get the first role
                Optional<Role> roleObject = ibRoleRepository.findById(primaryRoleId);
                
                if (roleObject.isPresent()) {
                    // Set the primary role in the role enum field
                    try {
                        // Remove the "ROLE_" prefix if it exists
                        String roleName = roleObject.get().getName();
                        if (roleName.startsWith("ROLE_")) {
                            roleName = roleName.substring(5); // Remove "ROLE_" prefix
                        }
                        user.setRole(UserRole.valueOf(roleName.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        System.out.println("Warning: Invalid role name: " + roleObject.get().getName());
                    }

                    // Add role as authority (with ROLE_ prefix)
                    String roleAuthority = "ROLE_" + roleObject.get().getName().toUpperCase();
                    grantedAuthoritiesList.add(new SimpleGrantedAuthority(roleAuthority));

                    // Add permissions as authorities
                    for (String permission : roleObject.get().getPermissions()) {
                        GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(permission);
                        grantedAuthoritiesList.add(grantedAuthority);
                    }
                }

                // Add any additional roles' permissions
                for (int i = 1; i < user.getRoles().size(); i++) {
                    String roleId = user.getRoles().get(i);
                    Optional<Role> additionalRole = ibRoleRepository.findById(roleId);
                    if (additionalRole.isPresent()) {
                        // Add the additional role as an authority
                        String roleAuthority = "ROLE_" + additionalRole.get().getName().toUpperCase();
                        grantedAuthoritiesList.add(new SimpleGrantedAuthority(roleAuthority));

                        // Add permissions
                        for (String permission : additionalRole.get().getPermissions()) {
                            GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(permission);
                            grantedAuthoritiesList.add(grantedAuthority);
                        }
                    }
                }
            } else {
                System.out.println("Warning: User " + username + " has no roles assigned");
            }

            user.setGrantedAuthoritiesList(grantedAuthoritiesList);
            return user;
        }
        return null;
    }
}
