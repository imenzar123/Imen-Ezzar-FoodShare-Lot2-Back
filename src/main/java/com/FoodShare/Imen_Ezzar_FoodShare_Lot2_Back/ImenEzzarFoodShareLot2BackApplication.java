package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.role.Role;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.role.RoleRepository;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.Gender;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.Skill;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableAsync
@SpringBootApplication
public class ImenEzzarFoodShareLot2BackApplication {

	public static void main(String[] args) {
		SpringApplication.run(ImenEzzarFoodShareLot2BackApplication.class, args);
	}
	@Bean
	@Transactional
	public CommandLineRunner runner(RoleRepository roleRepository,
									UserRepository userRepository,
									PasswordEncoder passwordEncoder) {
		return args -> {
			// D'abord créer les rôles si ils n'existent pas
			if (roleRepository.findByName("USER").isEmpty()) {
				roleRepository.save(Role.builder().name("USER").build());
			}
			if (roleRepository.findByName("ADMIN").isEmpty()) {
				roleRepository.save(Role.builder().name("ADMIN").build());
			}

			// Ensuite créer l'admin user
			if (userRepository.findByEmail("imenezzar@gmail.com").isEmpty()) {
				// Récupérer les rôles fraîchement depuis la base
				Role userRole = roleRepository.findByName("USER")
						.orElseThrow(() -> new RuntimeException("USER role not found"));

				User adminUser = User.builder()
						.firstname("imen")
						.lastname("ezzar")
						.gender(Gender.FEMALE)
						.skill(Skill.IT)
						.password(passwordEncoder.encode("1234imen"))
						.email("imenezzar@gmail.com")
						.roles(List.of(userRole))
						.enabled(true)
						.accountLocked(false)
						.build();

				userRepository.save(adminUser);
				System.out.println("Admin user created successfully!");
			}
		};
	}
}
