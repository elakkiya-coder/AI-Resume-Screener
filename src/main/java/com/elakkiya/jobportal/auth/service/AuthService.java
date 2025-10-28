package com.elakkiya.jobportal.auth.service;

import com.elakkiya.jobportal.auth.dto.LoginRequest;
import com.elakkiya.jobportal.auth.dto.LoginResponse;
import com.elakkiya.jobportal.auth.dto.RegisterRequest;
import com.elakkiya.jobportal.auth.entity.EmailVerificationToken;
import com.elakkiya.jobportal.auth.entity.Role;
import com.elakkiya.jobportal.auth.entity.User;
import com.elakkiya.jobportal.auth.repository.EmailVerificationTokenRepository;
import com.elakkiya.jobportal.auth.repository.UserRepository;
import com.elakkiya.jobportal.auth.security.EmailService;
import com.elakkiya.jobportal.auth.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {
    @Autowired
    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    //Initiate signup - validate,hash pw,create token record,send email
    public String initiateSignup(RegisterRequest req, Role role)
    {
        //validation
        if(userRepository.existsByEmail(req.getEmail()))
        {
            System.out.println("Email already exists...");
            throw new IllegalArgumentException("Email already registered");
        }
        if(!req.getPassword().equals(req.getConfirmPassword()))
        {
            throw new IllegalArgumentException("Passwords do not match");
        }

        //Hash password immediately
        String hashed = passwordEncoder.encode(req.getPassword());

        //Create 6 digit numeric token(string)
        String token = String.format("%06d",new Random().nextInt(900000)+100000);

        EmailVerificationToken ev = EmailVerificationToken.builder()
                .email(req.getEmail())
                .passwordHash(hashed)
                .role(role)
                .token(token)
                .expiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .build();

        tokenRepository.save(ev);

        // send email (or print)
        emailService.sendVerificationEmail(req.getEmail(), token);

        return "Verification code sent to email";
    }

    // Verify token and create actual user
    public String verifyAndCreateUser(String email, String token)
    {
        EmailVerificationToken ev = tokenRepository.findById(email)
                .orElseThrow(()->new IllegalArgumentException("No registration pending for this email"));

        if(ev.getExpiresAt().isBefore(Instant.now())){
            tokenRepository.deleteById(email);
            throw new IllegalArgumentException("Token expired");
        }

        if(!ev.getToken().equals(token)) {
            throw new IllegalArgumentException("Invalid token");
        }

        //Create and save user
        User user = User.builder()
                .email(ev.getEmail())
                .password(ev.getPasswordHash())
                .role(ev.getRole())
                .isVerified(true)
                .createdAt(Instant.now())
                .build();

        System.out.println(user.getEmail());

        userRepository.save(user);
        //clean temporary record
        tokenRepository.deleteById(email);

        return "User registered successfully";
    }

    public LoginResponse login(LoginRequest request)
    {
        //Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        //Verify password
        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            throw new RuntimeException("Invalid credentials");
        }

        //GenerateJwt
        String token = jwtUtils.generateToken(user.getId(),user.getRole().name());
        return new LoginResponse(token);
    }
}
