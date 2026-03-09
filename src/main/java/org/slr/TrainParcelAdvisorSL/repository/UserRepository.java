package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    long countByUserStatus(String status);
    User findByUsername(String username);
    List<User> findAllByUsername(String username);
    User findOneByUsername(String username);
    Optional<User> findByNic(String nic);
    User findOneByNic(String nic);
    User findOneByUsernameAndNic(String username, String nic);
    User findOneByUserId(String ibUserId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByNic(String nic);
    boolean existsByMobileNumber(String mobileNumber);
}
