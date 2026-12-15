package com.kwanzagest.utilizador.service;

import com.kwanzagest.utilizador.dto.request.UpdateUserRequest;
import com.kwanzagest.utilizador.dto.response.UserResponse;

import java.util.UUID;

public interface UserService {

    UserResponse getCurrentUser();

    UserResponse updateCurrentUser(UpdateUserRequest request);

    UserResponse getById(UUID id);

    void deactivateCurrentUser();
}