package com.commercex.commercex;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.commercex.commercex.user.model.Role;
import com.commercex.commercex.user.model.Seller;
import com.commercex.commercex.user.model.SellerStatus;
import com.commercex.commercex.user.model.User;
import com.commercex.commercex.user.repository.SellerRepository;
import com.commercex.commercex.user.repository.UserRepository;

@SpringBootApplication
public class CommercexApplication {

	public static void main(String[] args) {
		SpringApplication.run(CommercexApplication.class, args);
	}

	
		@Bean
	public CommandLineRunner demoData(
			UserRepository userRepository, 
			SellerRepository sellerRepository,
			PasswordEncoder passwordEncoder) { // <-- Inject PasswordEncoder
		return args -> {
			// Seed Seller 1
			if (userRepository.findByEmail("seller1@commercex.com").isEmpty()) {
				User user1 = User.builder()
						.email("seller1@commercex.com")
						.passwordHash(passwordEncoder.encode("Gopal@2005")) // <-- Encrypted with BCrypt!
						.firstName("John")
						.lastName("Doe")
						.role(Role.ROLE_SELLER) // <-- Assigned Role
						.build();
				User savedUser1 = userRepository.save(user1);

				Seller seller1 = Seller.builder()
						.user(savedUser1)
						.businessName("JD Tech Store")
						.status(SellerStatus.ACTIVE)
						.build();
				sellerRepository.save(seller1);
				System.out.println("--- DEMO SELLER 1 SEEDED ---");
			}

			// Seed Seller 2
			if (userRepository.findByEmail("seller2@commercex.com").isEmpty()) {
				User user2 = User.builder()
						.email("seller2@commercex.com")
						.passwordHash(passwordEncoder.encode("Gopal@2005")) // <-- Encrypted with BCrypt!
						.firstName("Jane")
						.lastName("Smith")
						.role(Role.ROLE_SELLER) // <-- Assigned Role
						.build();
				User savedUser2 = userRepository.save(user2);

				Seller seller2 = Seller.builder()
						.user(savedUser2)
						.businessName("TechMart Store")
						.status(SellerStatus.ACTIVE)
						.build();
				sellerRepository.save(seller2);
				System.out.println("--- DEMO SELLER 2 SEEDED ---");
			}

			// Seed a Customer (so we have a buyer to place orders!)
			if (userRepository.findByEmail("customer1@commercex.com").isEmpty()) {
				User customer = User.builder()
						.email("customer1@commercex.com")
						.passwordHash(passwordEncoder.encode("Gopal@2005")) // <-- Encrypted with BCrypt!
						.firstName("Alice")
						.lastName("Wonder")
						.role(Role.ROLE_CUSTOMER) // <-- Assigned ROLE_CUSTOMER
						.build();
				userRepository.save(customer);
				System.out.println("--- DEMO CUSTOMER SEEDED ---");
			}
		};
	}



}
