package com.pure_api.controllers;

import com.pure_api.dtos.UserDtoRequest;
import com.pure_api.dtos.UserDtoResponse;
import com.pure_api.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pure")
public class UserController {

    @Autowired
    private UserService userService;

    // Crea un nuevo usuario
    @PostMapping("/register")
    public ResponseEntity<UserDtoResponse> createUser(@RequestBody UserDtoRequest request){
        UserDtoResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
