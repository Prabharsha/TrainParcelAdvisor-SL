package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.Role;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IbRoleRepository extends CrudRepository<Role, String> {

}
