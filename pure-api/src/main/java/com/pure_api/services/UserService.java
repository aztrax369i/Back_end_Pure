package com.pure_api.services;

import com.pure_api.dtos.UserDtoRequest;
import com.pure_api.dtos.UserDtoResponse;
import com.pure_api.mappers.UserMapper;
import com.pure_api.models.User;
import com.pure_api.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    // Repository
    private UserRepository userRepository;
    // Mapper
    private UserMapper userMapper;

    // Constructor
    @Autowired
    public UserService(UserRepository userRepository, UserMapper userMapper){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    // Devuelve una lista de todos los usuarios
    public List<UserDtoResponse> getAllUsers(){
        List<User> usersList = userRepository.findAll();
        List<UserDtoResponse> response = new ArrayList<>();

        if(usersList.isEmpty()){
            return null;
        }

        usersList.forEach(user -> {
            UserDtoResponse userDtoResponse = userMapper.toDtoResponse(user);
            response.add(userDtoResponse);
        });

        return response;
    }

    // Obtiene un usuario por ID
    public UserDtoResponse getUserById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return userMapper.toDtoResponse(user);
    }

    // Crea un nuevo usuario
    public UserDtoResponse createUser(UserDtoRequest request){
        User newUser = userMapper.toEntity(request);
        userRepository.save(newUser);
        UserDtoResponse response = userMapper.toDtoResponse(newUser);
        return response;
    }

    // Actualiza un usuario
    public UserDtoResponse updateUser(Long id, UserDtoRequest request){
        User userUpdated = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userUpdated.setFirstName(request.firstName());
        userUpdated.setLastName(request.lastName());
        userUpdated.setEmail(request.email());
        userUpdated.setPasswordHash(request.passwordHash());
        userUpdated.setPhone(request.phone());
        userUpdated.setAcceptsMarketing(request.acceptsMarketing());
        userUpdated.setAcceptsTermsConditions(request.acceptsTermsConditions());

        userRepository.save(userUpdated);

        return userMapper.toDtoResponse(userUpdated);
    }

    // Elimina un usuario
    public Boolean deletedUser(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setIsActive(false);

        userRepository.save(user);

        return true;
    }
}
