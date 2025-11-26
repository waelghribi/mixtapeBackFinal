package com.poulina.model;

import com.poulina.dto.RoleView;
import com.poulina.enums.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import javax.persistence.*;

@Entity
@Table(name = "roles")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Role implements GrantedAuthority {

	@Id
	private Long id;

	@Enumerated(EnumType.STRING)
	private Roles authority;

	public Role(RoleView roleView) {
		this.id = roleView.id();
		this.authority = roleView.authority();
	}

	public Roles getAuthorityEnum() {
		return authority;
	}

	@Override
	public String getAuthority() {
		return authority.name();
	}

}
