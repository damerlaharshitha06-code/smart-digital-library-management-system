package com.library.controller;

import com.library.model.Member;
import com.library.service.MemberService;
import com.library.util.JwtUtil;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final MemberService memberService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          MemberService memberService,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.memberService = memberService;
        this.jwtUtil = jwtUtil;
    }

    // ================= LOGIN API =================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {

        try {

            String email = request.get("email");
            String username = request.get("username");
            String password = request.get("password");

            if (password == null || password.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Password is required"));
            }

            // Determine login identifier
            String loginIdentifier = email != null && !email.isBlank()
                    ? email
                    : username;

            if (loginIdentifier == null || loginIdentifier.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Email or Username is required"));
            }

            // Authenticate user
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginIdentifier, password)
            );

            // Fetch user
            Member member = memberService.getMemberByUsernameOrEmail(loginIdentifier);

            String token = jwtUtil.generateToken(
                    member.getUsername(),
                    member.getRole().name()
            );

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "username", member.getUsername(),
                    "role", member.getRole().name(),
                    "firstName", member.getFirstName(),
                    "memberId", member.getId()
            ));

        } catch (BadCredentialsException e) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid credentials. Please try again."));
        }
    }

    // ================= REGISTER API =================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Member member) {

        try {

            if (member.getUsername() == null || member.getPassword() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Username and password are required"));
            }

            Member savedMember = memberService.register(member);

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Registration successful",
                            "username", savedMember.getUsername()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}