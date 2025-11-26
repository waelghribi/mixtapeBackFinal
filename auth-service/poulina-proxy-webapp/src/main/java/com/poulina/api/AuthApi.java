package com.poulina.api;

import com.poulina.dto.AuthRequest;
import com.poulina.dto.CreateUserRequest;
import com.poulina.dto.RefreshDto;
import com.poulina.dto.UserView;
import com.poulina.model.Role;
import com.poulina.model.User;
import com.poulina.service.service.UserService;
import io.jsonwebtoken.JwtException;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.Instant;
import java.util.Map;

import static java.util.stream.Collectors.joining;

@Tag(name = "Authentication")
@RestController
@RequestMapping(path = "api/v1/auth")
@RequiredArgsConstructor
public class AuthApi {

    @Qualifier("authenticationManager")
    private final AuthenticationManager authenticationManager;

    private final JwtEncoder jwtEncoder;

    private final UserService userService;

    private final JwtDecoder jwtDecoder;

    @PostMapping("/login")
    public ResponseEntity<UserView> login(@RequestBody @Valid AuthRequest request) {
        try {
            var authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.motDePasse()));
            var user = (User) authentication.getPrincipal();
            var now = Instant.now();
            var expiry = 3600L;

            // Récupération des rôles en chaîne
            var scope = authentication.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(joining(" "));

            // Récupérer le premier rôle pour son ID
            Role firstRole = user.getRoles().stream().findFirst().orElse(null);
            Long roleId = firstRole != null ? firstRole.getId() : null;

            String centerName = ""; // valeur vide si non utilisée

            var claims = JwtClaimsSet.builder()
                    .issuer("com.poulina")
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(expiry))
                    .subject(user.getId() + "," + user.getNom())
                    .claim("rolesId", roleId)
                    .claim("roles", scope)
                    .claim("urlImage", "")
                    .claim("responsibleId", user.getResponsibleId())
                    .build();

            var token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

            // Refresh token
            var refreshExpiry = 7 * 24 * 3600L;
            var refreshClaims = JwtClaimsSet.builder()
                    .issuer("com.poulina")
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(refreshExpiry))
                    .subject(user.getId() + "," + user.getNom())
                    .claim("type", "refresh")
                    .claim("rolesId", roleId)
                    .claim("roles", scope)
                    .claim("urlImage", "")
                    .claim("responsibleId", user.getResponsibleId())
                    .build();

            var refreshToken = jwtEncoder.encode(JwtEncoderParameters.from(refreshClaims)).getTokenValue();

            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .body(new UserView(user.getId(), user.getNom(), user.getEmail(),  token, refreshToken));

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/register")
    public UserView register(@RequestBody @Valid CreateUserRequest request) {
        return userService.saveUser(request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshDto request) {
        String refreshToken = request.refreshToken();
        if (refreshToken == null) {
            return ResponseEntity.badRequest().body("Refresh token is missing");
        }

        try {
            Jwt jwt = jwtDecoder.decode(refreshToken);

            if (!"refresh".equals(jwt.getClaimAsString("type"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
            }

            var now = Instant.now();
            var accessExpiry = 36000L;

            var accessClaims = JwtClaimsSet.builder()
                    .issuer("com.poulina")
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(accessExpiry))
                    .subject(jwt.getSubject())
                    .claim("rolesId", jwt.getClaimAsString("rolesId"))
                    .claim("roles", jwt.getClaimAsString("roles"))
                    .claim("urlImage", jwt.getClaimAsString("urlImage"))
                    .claim("responsibleId", jwt.getClaimAsString("responsibleId"))
                    .build();

            var accessToken = jwtEncoder.encode(JwtEncoderParameters.from(accessClaims)).getTokenValue();

            var refreshExpiry = 7 * 24 * 3600L;
            var refreshClaims = JwtClaimsSet.builder()
                    .issuer("com.poulina")
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(refreshExpiry))
                    .subject(jwt.getSubject())
                    .claim("rolesId", jwt.getClaimAsString("rolesId"))
                    .claim("roles", jwt.getClaimAsString("roles"))
                    .claim("urlImage", jwt.getClaimAsString("urlImage"))
                    .claim("responsibleId", jwt.getClaimAsString("responsibleId"))
                    .claim("type", "refresh")
                    .build();

            var newRefreshToken = jwtEncoder.encode(JwtEncoderParameters.from(refreshClaims)).getTokenValue();

            return ResponseEntity.ok(Map.of("accessToken", accessToken, "refreshToken", newRefreshToken));

        } catch (JwtException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired refresh token");
        }
    }
}

