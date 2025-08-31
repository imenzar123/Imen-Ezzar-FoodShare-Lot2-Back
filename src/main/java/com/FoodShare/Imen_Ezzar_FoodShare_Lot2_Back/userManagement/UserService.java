package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.userManagement;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.UpdateProfileRequest;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.UserResponse;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface UserService {

    List<User> findAllUsers();
    List<UserResponse> finAllUsersExceptSelf(Authentication connectedUser);
    User updateUserProfile(Integer userId, UpdateProfileRequest request);
}
