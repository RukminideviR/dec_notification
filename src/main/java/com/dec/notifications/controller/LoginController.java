package com.dec.notifications.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.dec.notifications.dto.LoginRequest;
import com.dec.notifications.dto.LoginResponse;
import com.dec.notifications.dto.OtpRequest;
import com.dec.notifications.serviceimpl.LoginService;

@RestController
@CrossOrigin(origins = { "http://localhost:5173", "https://abcd1234.ngrok-free.app" })
public class LoginController {

    @Autowired
    private LoginService loginService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        LoginResponse response = loginService.login(
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<LoginResponse> verifyOtp(@RequestBody OtpRequest request) {
        LoginResponse response = loginService.verifyOtp(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(response);
    }


}
