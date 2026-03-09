package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IbRoleRepository extends JpaRepository<Role, String> {
}
