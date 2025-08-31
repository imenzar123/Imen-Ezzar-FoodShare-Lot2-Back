package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.userManagement;


import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.*;
import jakarta.persistence.EntityNotFoundException;

import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService{
UserRepository userRepository;
    UserMapper userMapper;
    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<UserResponse> finAllUsersExceptSelf(Authentication connectedUser) {
        User user = ((User) connectedUser.getPrincipal());
        return userRepository.findAllUsersExceptSelf(user.getId())
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
    }

    @Transactional
    public User updateUserProfile(Integer userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));


        user.setFirstname(request.getFirstname());
        user.setLastname(request.getLastname());
        user.setEmail(request.getEmail());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setSkill(request.getSkill());
        user.setGender(request.getGender());

        return userRepository.save(user);
    }
}
