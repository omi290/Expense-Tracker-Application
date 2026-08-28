package com.spendwise.service;

import com.spendwise.dto.UserRegistrationDto;
import com.spendwise.entity.User;

public interface UserService {
    User registerUser(UserRegistrationDto registrationDto);
    User findByUsername(String username);
    User getCurrentUser();
}
