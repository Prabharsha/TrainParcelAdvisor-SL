package org.slr.TrainParcelAdvisorSL.utils;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.entities.User;
import org.slr.TrainParcelAdvisorSL.enums.UserRole;
import org.slr.TrainParcelAdvisorSL.enums.UserStatus;
import org.slr.TrainParcelAdvisorSL.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.logging.Logger;

/**
 * Demo data seeder — inserts one user per role for system demonstration.
 *
 * Activate with Spring profile:  demo-seed
 *   e.g.  --spring.profiles.active=demo-seed
 *
 * Login credentials after seeding:
 *   ADMIN          | admin_demo     | Admin@123
 *   STATION_MASTER | stationmaster1 | StationMaster@123
 *   CUSTOMER       | customer_demo  | Customer@123
 */
@Component
@Profile("demo-seed")
@AllArgsConstructor
public class GenerateDemoHashes implements CommandLineRunner {

    private static final Logger LOGGER = Logger.getLogger(GenerateDemoHashes.class.getName());

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        LOGGER.info("=== Demo Seed: inserting sample users ===");

        seedUser("admin_demo",      "Admin@123",          UserRole.ADMIN,          "Admin Demo User",  "admin.demo@trainparcel.lk",       "199012345678", "0771234001", null);
        seedUser("stationmaster1",  "StationMaster@123",  UserRole.STATION_MASTER, "Nimal Perera",     "stationmaster1@trainparcel.lk",   "198523456789", "0772345002", "Colombo Fort");
        seedUser("customer_demo",   "Customer@123",       UserRole.CUSTOMER,       "Sumudu Silva",     "customer.demo@trainparcel.lk",    "200034567890", "0773456003", null);

        LOGGER.info("=== Demo Seed complete ===");
    }

    private void seedUser(String username, String rawPassword, UserRole role,
                          String fullName, String email, String nic,
                          String mobile, String station) {
        if (userRepository.existsByUsername(username)) {
            LOGGER.info("User already exists, skipping: " + username);
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEmail(email);
        user.setFullName(fullName);
        user.setNic(nic);
        user.setMobileNumber(mobile);
        user.setStation(station);
        user.setRole(role);
        user.setRoles(List.of(role.getRole()));
        user.setUserStatus(UserStatus.ACTIVE.getUserStat());
        user.setFailedLoginAttempts(0);

        userRepository.save(user);
        LOGGER.info("Created demo user: " + username + " (" + role + ")");
    }
}
