package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.auth;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ForgotPasswordRequest {
    @Email
    @NotBlank
    private String email;
}
