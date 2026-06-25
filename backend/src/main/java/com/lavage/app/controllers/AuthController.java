package com.lavage.app.controllers;

import com.lavage.app.models.ERole;
import com.lavage.app.models.Role;
import com.lavage.app.models.User;
import com.lavage.app.payload.request.LoginRequest;
import com.lavage.app.payload.request.SignupRequest;
import com.lavage.app.payload.response.JwtResponse;
import com.lavage.app.payload.response.MessageResponse;
import com.lavage.app.repository.RoleRepository;
import com.lavage.app.repository.UserRepository;
import com.lavage.app.payload.request.ForgotPasswordRequest;
import com.lavage.app.payload.request.ResetPasswordRequest;
import com.lavage.app.models.PasswordResetToken;
import com.lavage.app.repository.PasswordResetTokenRepository;
import com.lavage.app.services.EmailService;
import com.lavage.app.security.jwt.JwtUtils;
import com.lavage.app.security.services.UserDetailsImpl;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    PasswordResetTokenRepository tokenRepository;

    @Autowired
    EmailService emailService;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User(signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                encoder.encode(signUpRequest.getPassword()),
                signUpRequest.getFullName());

        user.setPhone(signUpRequest.getPhone());

        Set<String> strRoles = signUpRequest.getRoles();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null || strRoles.isEmpty()) {
            Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role) {
                    case "admin_lavage":
                        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN_LAVAGE)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(adminRole);
                        break;
                    case "super_admin":
                        Role superAdminRole = roleRepository.findByName(ERole.ROLE_SUPER_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(superAdminRole);
                        break;
                    default:
                        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(userRole);
                }
            });
        }

        user.setRoles(roles);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        Optional<User> userOptional = userRepository.findByUsernameOrEmail(request.getEmail(), request.getEmail());
        if (!userOptional.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: User not found."));
        }
        User user = userOptional.get();
        String token = UUID.randomUUID().toString();
        PasswordResetToken myToken = new PasswordResetToken(token, user);
        tokenRepository.save(myToken);
        
        String resetUrl = "http://localhost:4201/reset-password?token=" + token;
        String htmlContent = "<h3>Réinitialisation de mot de passe</h3>"
                + "<p>Pour réinitialiser votre mot de passe, cliquez sur le lien ci-dessous :</p>"
                + "<a href=\"" + resetUrl + "\" style=\"display: inline-block; padding: 10px 20px; background-color: #1976d2; color: white; text-decoration: none; border-radius: 5px;\">Réinitialiser mon mot de passe</a>"
                + "<br><br><p>Si le bouton ne fonctionne pas, copiez ce lien : <br>" + resetUrl + "</p>";
        try {
            emailService.sendHtmlEmail(user.getEmail(), "Réinitialisation de mot de passe", htmlContent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Failed to send email. Please check configuration."));
        }
        return ResponseEntity.ok(new MessageResponse("Password reset email sent!"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        Optional<PasswordResetToken> tokenOptional = tokenRepository.findByToken(request.getToken());
        if (!tokenOptional.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid token."));
        }
        PasswordResetToken resetToken = tokenOptional.get();
        if (resetToken.getExpiryDate().before(new Date())) {
            tokenRepository.delete(resetToken);
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Token expired."));
        }
        
        User user = resetToken.getUser();
        user.setPassword(encoder.encode(request.getNewPassword()));
        userRepository.save(user);
        tokenRepository.delete(resetToken);
        
        return ResponseEntity.ok(new MessageResponse("Password updated successfully!"));
    }
}
