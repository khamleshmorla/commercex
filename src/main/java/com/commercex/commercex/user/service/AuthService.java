package com.commercex.commercex.user.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.commercex.commercex.security.JwtService;
import com.commercex.commercex.user.dto.AuthResponse;
import com.commercex.commercex.user.dto.LoginRequest;
import com.commercex.commercex.user.dto.RegisterRequest;
import com.commercex.commercex.user.model.Role;
import com.commercex.commercex.user.model.Seller;
import com.commercex.commercex.user.model.SellerStatus;
import com.commercex.commercex.user.model.User;
import com.commercex.commercex.user.repository.SellerRepository;
import com.commercex.commercex.user.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request){

        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = User.builder()
                        .email(request.getEmail())
                        .passwordHash(passwordEncoder.encode(request.getPassword()))
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .role(request.getRole())
                        .build();
        
        User savedUser = userRepository.save(user);

        if(request.getRole() == Role.ROLE_SELLER){

            if(request.getBusinessName() == null || request.getBusinessName().isBlank()){
                throw new IllegalArgumentException("Bussiness name is required for seller registration");
            }

            Seller seller = Seller.builder()
                            .user(savedUser)
                            .businessName((request.getBusinessName()))
                            .status(SellerStatus.ACTIVE)
                            .build();
            sellerRepository.save(seller);
        }

            UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                                       .username(savedUser.getEmail())
                                       .password(savedUser.getPasswordHash())
                                       .authorities(savedUser.getRole().name())
                                       .build();

            
            String jwtToken = jwtService.generateToken(userDetails);

            return AuthResponse.builder()
                                .token(jwtToken)
                                .email(savedUser.getEmail())
                                .role(savedUser.getRole().name())
                                .build();
                                                                              
    }

    public AuthResponse login(LoginRequest request){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user =  userRepository.findByEmail(request.getEmail()).orElseThrow(()-> new IllegalArgumentException("User not found"));

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                                    .username(user.getEmail())
                                    .password(user.getPasswordHash())
                                    .authorities(user.getRole().name())
                                    .build();
        String jwtToken = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                           .token(jwtToken)
                           .email(request.getEmail())
                           .role(user.getRole().name())
                           .build();
    }
}
