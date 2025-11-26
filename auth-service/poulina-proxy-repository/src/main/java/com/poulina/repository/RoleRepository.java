package com.poulina.repository;

import com.poulina.dto.RoleView;
import com.poulina.enums.Roles;
import com.poulina.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

	List<RoleView> findByAuthority(Roles authority);

	Role findRoleByAuthority(Roles roles);

	List<Role> findRolesByAuthorityNotIn(List<Roles> authority);

}
