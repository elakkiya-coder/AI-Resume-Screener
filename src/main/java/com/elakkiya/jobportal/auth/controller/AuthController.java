package com.elakkiya.jobportal.auth.controller;

import com.elakkiya.jobportal.auth.dto.LoginRequest;
import com.elakkiya.jobportal.auth.dto.LoginResponse;
import com.elakkiya.jobportal.auth.dto.RegisterRequest;
import com.elakkiya.jobportal.auth.dto.VerifyRequest;
import com.elakkiya.jobportal.auth.entity.Role;
import com.elakkiya.jobportal.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private final AuthService authService;

    //candidate signup
    @PostMapping("/register/candidate")
    public ResponseEntity<?> registerCandidate(@RequestBody RegisterRequest req){
        String msg = authService.initiateSignup(req, Role.CANDIDATE);
        return ResponseEntity.ok(msg);
    }

    //Recruiter signup
    @PostMapping("/register/recruiter")
    public ResponseEntity<?> registerRecruiter(@RequestBody RegisterRequest req){
        String msg = authService.initiateSignup(req, Role.RECRUITER);
        return ResponseEntity.ok(msg);
    }

    //verify token
    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyRequest req){
        String msg = authService.verifyAndCreateUser(req.getEmail(),req.getToken());
        return ResponseEntity.ok(msg);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req)
    {
        LoginResponse response = authService.login(req);
        return ResponseEntity.ok(response);
    }
}
