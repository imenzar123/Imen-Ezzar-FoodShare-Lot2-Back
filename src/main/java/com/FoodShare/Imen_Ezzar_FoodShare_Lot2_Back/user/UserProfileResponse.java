package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
public class UserProfileResponse {
    private Integer id;
    private String firstname;
    private String lastname;
    private String email;
    private LocalDate dateOfBirth;
    private Gender gender;
    private Skill skill;
    private UserStatsResponse stats;
    private boolean isOnline;

    public static UserProfileResponse fromUser(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .dateOfBirth(user.getDateOfBirth())
                .gender(user.getGender())
                .skill(user.getSkill())
                .stats(UserStatsResponse.fromUser(user))
                .isOnline(user.isUserOnline())
                .build();
    }
}