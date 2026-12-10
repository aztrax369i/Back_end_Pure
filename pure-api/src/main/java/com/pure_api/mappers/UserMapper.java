package com.pure_api.mappers;

import com.pure_api.dtos.UserDtoRequest;
import com.pure_api.dtos.UserDtoResponse;
import com.pure_api.models.User;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;

@Component
public class UserMapper {

    // Convierte una Request a Entidad
    public User toEntity(UserDtoRequest request){

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPasswordHash(request.passwordHash());
        user.setPhone(request.phone());
        user.setAcceptsMarketing(request.acceptsMarketing());
        user.setAcceptsTermsConditions(request.acceptsTermsConditions());
        user.setIsActive(true);
        user.setCreatedAt(ZonedDateTime.now());

        return user;
    }

    // Covierte una Entidad a un Response
    public UserDtoResponse toDtoResponse(User user){

        UserDtoResponse userResponse = new UserDtoResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getAcceptsMarketing(),
                user.getAcceptsTermsConditions()
        );

        return userResponse;
    }
}
