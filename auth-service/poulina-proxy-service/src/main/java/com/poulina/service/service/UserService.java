package com.poulina.service.service;

import com.poulina.dto.*;
import com.poulina.model.User;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

	UserView saveUser(CreateUserRequest request);

	User getUserById(Long id);

	ProfileDto getProfile(Long idUser);

	void changeRoleUser(Long idUser, ChangeRoleUserDto request);

	void initUser(User request);

	Page<ListUserDto> getAllAdmins(int page, int size);

	boolean usernameExists(String username);

	ProfileDto updateProfileUser(Long id, UpdateUserDto request);

	Page<ListUserDto> searchUser(SearchRequest request, int page, int size);

}
