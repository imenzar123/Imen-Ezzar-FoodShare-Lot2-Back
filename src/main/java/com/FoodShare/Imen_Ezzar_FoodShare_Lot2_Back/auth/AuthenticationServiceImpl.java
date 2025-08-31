package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.auth;


import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.email.EmailService;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.email.EmailTemplateName;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.role.RoleRepository;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.security.JwtService;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.*;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

@RequiredArgsConstructor
@Service
public class AuthenticationServiceImpl implements AuthenticationService{



    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRespository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenRepository tokenRepository;
    private final EmailService emailService;
    private final ForgotPasswordTokenRepository forgotPasswordTokenRepository;
    @Value("${application.mailing.frontend.activation-url}")
    private String activationUrl;
    @Value("${application.mailing.frontend.reset-password-url}")
    private String resetPasswordUrl;
    @Override
    public void register(RegistrationRequest request) throws MessagingException {
        var userRole = roleRepository.findByName("USER")
                // todo - better exception handling
                .orElseThrow(() -> new IllegalStateException("User Role Not Found"));
        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .accountLocked(false)
                .enabled(false)
                .dateOfBirth(request.getDateOfBirth())

                .gender(request.getGender())
                .missionCompleted(0)
                .skill(request.getSkill())
                .point(0)
                .hourEffected(0.0)
                .roles(List.of(userRole))
                .build();
        userRespository.save(user);
        sendValidationEmail(user);
    }
    public void activateAccount(String token) throws MessagingException {
        Token saveToken = tokenRepository.findByToken(token)
                // todo - exception had to be defined
                .orElseThrow(() -> new RuntimeException("Invalid token"));
        if(LocalDateTime.now().isAfter(saveToken.getExpiresAt())) {
            sendValidationEmail(saveToken.getUser());
            throw new RuntimeException("activation has expired . A new Token has been Send to the same email adress ");
        }
        var user = userRespository.findById(saveToken.getUser().getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEnabled(true);
        userRespository.save(user);
        saveToken.setValidatedAt(LocalDateTime.now());
        tokenRepository.save(saveToken);
    }

    private void sendValidationEmail(User user) throws MessagingException {
        var newToken = generateAndSaveActivationToken(user);

        emailService.sendEmail(
                user.getEmail(),
                user.FullName(),
                EmailTemplateName.ACTIVATE_ACCOUNT,
                activationUrl,
                newToken,
                "Account Activation"

        );
    }
    private String  generateAndSaveActivationToken(User user) {
        String generatedToken = generateActivationCode(6);
        var token = Token.builder()
                .token(generatedToken)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .user(user)
                .build();
        tokenRepository.save(token);
        return generatedToken;
    }
    private String generateActivationCode(int length) {
        String characters = "0123456789";
        StringBuilder codeBuilder = new StringBuilder();
        SecureRandom secureRandom = new SecureRandom();
        for (int i = 0; i < length; i++) {
            int randomIndex = secureRandom.nextInt(characters.length());
            codeBuilder.append(characters.charAt(randomIndex));

        }
        return codeBuilder.toString();
    }
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var claims = new HashMap<String,Object>();
        var user = ((User) auth.getPrincipal());
        claims.put("fullName", user.FullName());
        var jwtToken = jwtService.generateToken(claims,user);
        User user1= userRespository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("No user with this id"));
        user1.setLastSeen(LocalDateTime.now());
        userRespository.save(user1);
        return AuthenticationResponse.builder()

                .token(jwtToken)
                .id(user.getId())
                .build();
    }

    private String  generateAndSaveForgetPasswordToken(User user) {
        String generatedToken = generateActivationCode(6);
        var token = ForgotPasswordToken.builder()
                .token(generatedToken)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .user(user)
                .build();
        forgotPasswordTokenRepository.save(token);
        return generatedToken;
    }
    private void generateForgetPasswordEmail(User user) throws MessagingException {
        var newToken = generateAndSaveForgetPasswordToken(user);
        String resetUrl = resetPasswordUrl + "/reset-password?token=" + newToken;
        emailService.sendEmail(
                user.getEmail(),
                user.FullName(),
                EmailTemplateName.RESET_PASSWORD,
                resetUrl,
                newToken,
                "Reset Password"

        );
    }
    public void sendResetPasswordEmail(String email) throws MessagingException {
        var user = userRespository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No user with this email"));

          generateForgetPasswordEmail(user);
    }

    public void resetPassword(String token, String newPassword) {
        ForgotPasswordToken savedToken = forgotPasswordTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));

        if (LocalDateTime.now().isAfter(savedToken.getExpiresAt())) {
            throw new RuntimeException("Token expired");
        }

        var user = savedToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRespository.save(user);

        savedToken.setValidatedAt(LocalDateTime.now());
        forgotPasswordTokenRepository.save(savedToken);
    }

}
