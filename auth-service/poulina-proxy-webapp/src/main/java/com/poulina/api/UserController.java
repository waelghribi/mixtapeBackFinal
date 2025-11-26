package com.poulina.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poulina.dto.*;
import com.poulina.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.Min;

@Validated
@RestController
@RequestMapping(path = "api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("admins")
    public ResponseEntity<Page<ListUserDto>> getAllUsers(@RequestParam(value = "page", defaultValue = "0") int page,
                                                         @RequestParam(value = "size", defaultValue = "5") int size) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getAllAdmins(page, size));
    }

    @PostMapping("/search-user")
    public ResponseEntity<Page<ListUserDto>> searchUser(@RequestParam(value = "page", defaultValue = "0") int page,
                                                        @RequestParam(value = "size", defaultValue = "5") int size, @RequestBody SearchRequest searchRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.searchUser(searchRequest, page, size));
    }

    @GetMapping("exist-by-username/{username}")
    public ResponseEntity<Boolean> existByUsername(@PathVariable String username) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.usernameExists(username));
    }

    @PatchMapping("/change-role/{idUser}")
    public ResponseEntity<Void> changerRoleUser(@PathVariable Long idUser, @RequestBody ChangeRoleUserDto request) {
        userService.changeRoleUser(idUser, request);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/profile/{idUser}")
    public ResponseEntity<ProfileDto> getProfile(@PathVariable Long idUser) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getProfile(idUser));
    }

    @PatchMapping("/update-profile/{idUser}")
    public ResponseEntity<ProfileDto> updateProfile(
            @PathVariable @Min(1) Long idUser,
            @RequestBody @Valid UpdateUserDto updateUserDto) {

        return ResponseEntity.ok(userService.updateProfileUser(idUser, updateUserDto));
    }


}
