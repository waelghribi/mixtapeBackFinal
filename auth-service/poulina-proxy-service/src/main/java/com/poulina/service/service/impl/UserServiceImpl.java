package com.poulina.service.service.impl;

import com.poulina.dto.*;
import com.poulina.enums.Roles;
import com.poulina.exception.EmailAlreadyExistsException;
import com.poulina.exception.UserNotFoundException;
import com.poulina.mapper.ListUserMapper;
import com.poulina.mapper.UserEditMapper;
import com.poulina.mapper.UserViewMapper;
import com.poulina.model.Role;
import com.poulina.model.User;
import com.poulina.repository.RoleRepository;
import com.poulina.repository.UserRepo;
import com.poulina.service.service.S3Service;
import com.poulina.service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.lang.String.format;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserDetailsService, UserService {

	private final UserRepo userRepo;

	private final UserEditMapper userEditMapper;

	private final UserViewMapper userViewMapper;

	private final ListUserMapper listUserMapper;

	private final PasswordEncoder passwordEncoder;

	private final RoleRepository roleRepository;

	private final S3Service s3Service;

	private final FiltersSpecification<User> userFiltersSpecification;

	private final RestTemplate restTemplate;


	@Autowired
	private HttpServletRequest httpServletRequest;

	private String getAuthToken() {
		String bearerToken = httpServletRequest.getHeader("Authorization");
		if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}
		return null;
	}

	public UserDetails loadUserByUsername(String nom) throws UsernameNotFoundException {
		return userRepo.findByEmail(nom)
			.orElseThrow(() -> new UsernameNotFoundException(format("User with username - %s, not found", nom)));
	}

    @Transactional
    public UserView saveUser(CreateUserRequest request) {
        // Vérifie si l'email existe déjà
        if (userRepo.existsByEmail(request.nom())) {
            throw new ValidationException("Email exists!");
        }

        // Vérifie la correspondance des mots de passe
        if (!request.motDePasse().equals(request.reMotDePasse())) {
            throw new ValidationException("Passwords don't match!");
        }

        // Crée l'utilisateur via le mapper
        User user = userEditMapper.create(request);

        // Encode le mot de passe
        user.setMotDePasse(passwordEncoder.encode(request.motDePasse()));

        // Sauvegarde dans la base
        userRepo.save(user);

        // Retourne une vue utilisateur
        return userViewMapper.toUserView(user, null, null);
    }


    public User getUserById(Long id) {
		return userRepo.findById(id).orElseThrow(() -> new UserNotFoundException("User not found!"));
	}

    public ProfileDto getProfile(Long idUser) {
        User user = getUserById(idUser);
        ProfileDto profileDto = new ProfileDto();

        profileDto.setUsername(user.getEmail());    // anciennement getUsername()
        profileDto.setFullName(user.getNom());      // anciennement getFullName()

        // Si tu n’as pas ces champs dans l’entité, tu peux soit les ajouter :
        // profileDto.setImageName(user.getImageName());
        // profileDto.setPhone(user.getPhone());

        return profileDto;
    }


    public void changeRoleUser(Long idUser, ChangeRoleUserDto request) {
        User user = getUserById(idUser);
        Role role = roleRepository.findRoleByAuthority(Roles.fromString(request.role()));
        List<Role> roles = new ArrayList<>();
        roles.add(role);
        user.setRoles(roles);  // <-- correction ici
        userRepo.save(user);
    }


    @Transactional
    public void initUser(User request) {
        request.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        userRepo.save(request);
    }


    public Page<ListUserDto> getAllAdmins(int page, int size) {
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		List<Role> roles = new ArrayList<>();
		Page<User> userPage = userRepo.findAllByAuthoritiesNotInAndEnabledTrue(roles, pageRequest);
		return userPage.map(listUserMapper::mapToDto);
	}

	public boolean usernameExists(String username) {
		return userRepo.existsByEmail(username);
	}

    @Override
    public ProfileDto updateProfileUser(Long id, UpdateUserDto request) {
        User userToUpdate = getUserById(id);

        // Mise à jour du nom
        if (request.fullName() != null && !request.fullName().isEmpty()) {
            userToUpdate.setNom(request.fullName()); // nom au lieu de fullName
        }

        // Mise à jour de l'email
        if (request.username() != null && !request.username().isEmpty()) {
            Optional<User> existingUser = userRepo.findByEmail(request.username());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                throw new EmailAlreadyExistsException("Ce mail est déjà utilisé par un autre utilisateur.");
            }
            userToUpdate.setEmail(request.username()); // email au lieu de username
        }



        userRepo.save(userToUpdate);

        // Synchronisation avec le service patrimoine
        try {
            Long responsibleId = userToUpdate.getResponsibleId();
            String url = "http://poulina-patrimoine-service/api/responsible/" + responsibleId;

            ResponsibleUpdateRequest updateRequest = new ResponsibleUpdateRequest();
            updateRequest.setFullName(userToUpdate.getNom()); // nom
            updateRequest.setEmail(userToUpdate.getEmail()); // email


            HttpHeaders headers = new HttpHeaders();
            String token = getAuthToken();
            if (token != null) {
                headers.setBearerAuth(token);
            } else {
                log.warn("Pas de token JWT disponible dans le contexte");
            }

            HttpEntity<ResponsibleUpdateRequest> entity = new HttpEntity<>(updateRequest, headers);
            restTemplate.exchange(url, HttpMethod.PUT, entity, Void.class);

            log.info("Responsible (ID {}) mis à jour avec succès", responsibleId);
        } catch (Exception e) {
            log.error("Erreur de synchro avec patrimoine-service : {}", e.getMessage());
        }

        // Retour du profil mis à jour
        return getProfile(userToUpdate.getId());
    }





    @Override
	public Page<ListUserDto> searchUser(SearchRequest request, int page, int size) {
		List<SearchDto> searchDtoList = userFiltersSpecification.fillSearchDtoList(User.class, request);
		Specification<User> searchSpecification = userFiltersSpecification.getSearchSpecification(searchDtoList);
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
		Page<User> employeePage = userRepo.findAll(searchSpecification, pageRequest);
		return employeePage.map(listUserMapper::mapToDto);
	}

}
