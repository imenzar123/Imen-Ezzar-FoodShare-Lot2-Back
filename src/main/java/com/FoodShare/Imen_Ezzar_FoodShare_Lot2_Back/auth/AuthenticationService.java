package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.auth;


import jakarta.mail.MessagingException;


public interface AuthenticationService {
     void register(RegistrationRequest request) throws MessagingException;
    void activateAccount(String token) throws MessagingException;
    AuthenticationResponse authenticate(AuthenticationRequest request);
    void sendResetPasswordEmail(String email) throws MessagingException;
    void resetPassword(String token, String newPassword);

}
