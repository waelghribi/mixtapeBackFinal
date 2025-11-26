package com.poulina.service.util;

import com.poulina.dto.TokenContentDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class JwtUtil {

	private JwtUtil() {
	}

	public static TokenContentDto getToken() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
			TokenContentDto tokenDto = new TokenContentDto();
			tokenDto.setToken(jwt.getTokenValue());
			tokenDto.setId(Long.valueOf(jwt.getSubject().split(",")[0]));
			return tokenDto;

		}
		throw new IllegalStateException("No JWT token found");
	}

}
