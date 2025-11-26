package com.poulina.mapper;

import com.poulina.dto.UserView;
import com.poulina.model.User;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserViewMapper {

    public UserView toUserView(User user, String token, String refresh) {
        return new UserView(
                user.getId(),
                user.getEmail(),  // email comme identifiant
                user.getNom(),    // nom complet
                token,
                refresh
        );
    }
}