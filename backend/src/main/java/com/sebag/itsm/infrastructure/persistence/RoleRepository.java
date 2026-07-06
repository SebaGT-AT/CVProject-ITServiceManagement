package com.sebag.itsm.infrastructure.persistence;

import com.sebag.itsm.domain.auth.Role;
import com.sebag.itsm.domain.auth.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
