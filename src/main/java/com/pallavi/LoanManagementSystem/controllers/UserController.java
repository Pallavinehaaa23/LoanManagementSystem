package com.pallavi.LoanManagementSystem.controllers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.pallavi.LoanManagementSystem.DTO.LoginRequest;
import com.pallavi.LoanManagementSystem.entity.User;
// Ensure this points to your User entity
import com.pallavi.LoanManagementSystem.repositories.UserRepo;
import com.pallavi.LoanManagementSystem.security.jwt.AESUtil;
import com.pallavi.LoanManagementSystem.security.jwt.JwtUtils;

@RestController
public class UserController {
    @Autowired
    private UserRepo userRepo;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        user.setCreatedAt(LocalDateTime.now()); 
        user.setUpdatedAt(LocalDateTime.now()); // Added missing semicolon
        user.setIsActive(true); 

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        System.out.println("role is"+user.getRole());
//        System.out.println("epwd is"+user.getEmailpassword());
        if ("LOAN_OFFICER".equals(user.getRole())) {
            String encryptedEmailPassword = AESUtil.encrypt(user.getEmailpassword());
            user.setEmailpassword(encryptedEmailPassword);
        }

        System.out.println("epwd is"+user.getEmailpassword());  
        User finalUser = userRepo.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(finalUser); // Correctly return ResponseEntity
    }
    @GetMapping("/api/users")
    public List<User> findUsers(){
    	List<User>users=userRepo.findAll();
    	return users;
    }

@GetMapping("/api/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/api/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        return userRepo.findById(id).map(user -> {
            user.setName(updatedUser.getName());
            user.setEmail(updatedUser.getEmail());
            user.setUpdatedAt(LocalDateTime.now());
            user.setIsActive(updatedUser.getIsActive());
            return ResponseEntity.ok(userRepo.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (userRepo.existsById(id)) {
            userRepo.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }



    @Autowired
    private JwtUtils jwtUtils; // Your JWT utility class

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepo.findByEmail(request.getEmail())
            .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid password");
        }

        // ✅ Generate JWT token
        String token = jwtUtils.generateTokenFromUsername(user.getEmail());

        // ✅ Return token and role in response
        Map<String, Object> response = new HashMap<>();
        response.put("email", user.getEmail());
        response.put("password", user.getPassword());
        response.put("name", user.getName());
        response.put("token", token);
        response.put("role", user.getRole());
        response.put("id", user.getId());
        response.put("emailpassword", user.getEmailpassword());
        response.put("message", "Login successful");

        return ResponseEntity.ok(response);
    }




    
}
