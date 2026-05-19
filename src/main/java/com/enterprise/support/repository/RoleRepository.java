package com.enterprise.support.repository;

import com.enterprise.support.entity.Role;
import com.enterprise.support.entity.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
