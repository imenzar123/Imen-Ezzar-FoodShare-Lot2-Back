package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.userManagement;


import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@AllArgsConstructor
public class UserController {
     UserService userService;
     UserRepository userRepository;


    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.findAllUsers();
        return ResponseEntity.ok(users);
    }
    @GetMapping("/all")
    public ResponseEntity<List<UserResponse>> getAllUsers1(Authentication authentication) {
        return ResponseEntity.ok(userService.finAllUsersExceptSelf(authentication));
    }
    @GetMapping("/me/stats")
    public ResponseEntity<UserStatsResponse> getUserStats(Authentication connectedUser) {
        User user = ((User) connectedUser.getPrincipal());
        User user1 = userRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return ResponseEntity.ok(UserStatsResponse.fromUser(user1));
    }
    @GetMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> getMyProfile(Authentication connectedUser) {
        User user = ((User) connectedUser.getPrincipal());
        User user1 = userRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        if (user1.getBadge() == null) {
            user1.setBadge(Badge.NOVICE);
            userRepository.save(user1);
        }
        return ResponseEntity.ok(UserProfileResponse.fromUser(user1));
    }

    @PutMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication connectedUser) {

        User user = ((User) connectedUser.getPrincipal());
        User updatedUser = userService.updateUserProfile(user.getId(), request);

        return ResponseEntity.ok(UserProfileResponse.fromUser(updatedUser));
    }
}
