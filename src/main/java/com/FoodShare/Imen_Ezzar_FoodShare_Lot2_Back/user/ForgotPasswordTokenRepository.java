package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ForgotPasswordTokenRepository extends JpaRepository<ForgotPasswordToken,Integer> {
    Optional<ForgotPasswordToken> findByToken(String token);
}
