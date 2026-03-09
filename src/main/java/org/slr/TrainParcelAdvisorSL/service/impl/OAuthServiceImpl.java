package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.entities.User;
import org.slr.TrainParcelAdvisorSL.entities.Role;
import org.slr.TrainParcelAdvisorSL.enums.UserRole;
import org.slr.TrainParcelAdvisorSL.repository.IbRoleRepository;
import org.slr.TrainParcelAdvisorSL.repository.UserRepository;
import org.slr.TrainParcelAdvisorSL.service.OAuthService;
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

            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                String primaryRoleId = user.getRoles().get(0);
                Optional<Role> roleObject = ibRoleRepository.findById(primaryRoleId);

                if (roleObject.isPresent()) {
                    try {
                        String roleName = roleObject.get().getName();
                        if (roleName.startsWith("ROLE_")) {
                            roleName = roleName.substring(5);
                        }
                        user.setRole(UserRole.valueOf(roleName.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        System.out.println("Warning: Invalid role name: " + roleObject.get().getName());
                    }

                    String roleAuthority = "ROLE_" + roleObject.get().getName().toUpperCase();
                    grantedAuthoritiesList.add(new SimpleGrantedAuthority(roleAuthority));

                    for (String permission : roleObject.get().getPermissions()) {
                        GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(permission);
                        grantedAuthoritiesList.add(grantedAuthority);
                    }
                }

                for (int i = 1; i < user.getRoles().size(); i++) {
                    String roleId = user.getRoles().get(i);
                    Optional<Role> additionalRole = ibRoleRepository.findById(roleId);
                    if (additionalRole.isPresent()) {
                        String roleAuthority = "ROLE_" + additionalRole.get().getName().toUpperCase();
                        grantedAuthoritiesList.add(new SimpleGrantedAuthority(roleAuthority));

                        for (String permission : additionalRole.get().getPermissions()) {
                            GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(permission);
                            grantedAuthoritiesList.add(grantedAuthority);
                        }
                    }
                }
            }

            user.setGrantedAuthoritiesList(grantedAuthoritiesList);
            return user;
        }
        return null;
    }
}
