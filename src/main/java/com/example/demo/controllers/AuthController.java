package com.example.demo.controllers;

import com.example.demo.dto.NewPasswordRequestDTO;
import com.example.demo.dto.SigninRequestDTO;
import com.example.demo.dto.SignupRequestDTO;
import com.example.demo.dto.UserProfileDTO;
import com.example.demo.entity.User;
import com.example.demo.service.AuthService;
import com.example.demo.service.UserService;
import com.example.demo.utils.JwtUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserService userService;

    @Autowired
    public AuthController(
        AuthService authService,
        PasswordEncoder passwordEncoder,
        JwtUtils jwtUtils,
        UserService userService
    ) {
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequestDTO userRequest) {
        User user = new User();

        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());

        /*
         * Hash user password
         */
        String hashedPassword = passwordEncoder.encode(
            userRequest.getPassword()
        );
        user.setPassword(hashedPassword);

        /*
         *  Save the user to the database using UserService.
         */
        User savedUser = authService.saveUser(user);

        if (savedUser == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Failed to register user");

            return ResponseEntity.badRequest().body(errorResponse);
        }

        Map<String, String> successMessage = new HashMap<>();
        successMessage.put("message", "User registered successfully");
        successMessage.put(
            "token",
            "Bearer " + jwtUtils.generateToken(savedUser.getId())
        );

        return ResponseEntity.ok(successMessage);
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody SigninRequestDTO user) {
        /*
         * Parse RequestBody in a new User empty class
         */

        User UserData = new User();
        UserData.setEmail(user.getEmail());
        UserData.setPassword(user.getPassword());

        /*
         * Find user by email into db and verify if user exists
         */
        Optional<User> UserDB = authService.findByEmail(UserData.getEmail());

        Map<String, String> errorResponse = new HashMap<>();

        if (UserDB.isEmpty()) {
            errorResponse.put("message", "Invalid credentials");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        /*
         * Compare passwords using passwordEncoder.matches()
         */
        if (
            !passwordEncoder.matches(
                UserData.getPassword(),
                UserDB.get().getPassword()
            )
        ) {
            errorResponse.put("message", "Invalid credentials");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        /*
         * Response success message if password marches
         */
        Map<String, String> successMessage = new HashMap<>();
        successMessage.put("message", "Welcome!");
        successMessage.put(
            "token",
            "Bearer " + jwtUtils.generateToken(UserDB.get().getId())
        );

        return ResponseEntity.ok(successMessage);
    }

    @PostMapping("/update-password")
    public ResponseEntity<?> updatePassword(
        @RequestBody NewPasswordRequestDTO NewPasswordRequestDTO,
        @AuthenticationPrincipal String userId
    ) {
        /*
         * Get user by id
         */

        Optional<User> userOpt = authService.findById(UUID.fromString(userId));

        /*
         * If user doesnt exist
         */
        userOpt.orElseThrow(() -> new RuntimeException("User not found"));

        /*
         * Set new password to userOpt
         */
        userOpt.ifPresent(user -> {
            /*
             * Hash the new password before saving it to the database
             */
            String hashedPassword = passwordEncoder.encode(
                NewPasswordRequestDTO.getNewPassword()
            );

            user.setPassword(hashedPassword);
            authService.saveUser(user);
        });

        Map<String, String> successMessage = new HashMap<>();
        successMessage.put("message", "Password updated successfully");
        return ResponseEntity.ok(successMessage);
    }
}
