package com.banking.transaction.service;

import com.banking.transaction.model.User;
import com.banking.transaction.repository.UserRepository;
import com.banking.transaction.security.JwtTokenProvider;
import com.banking.transaction.util.EncryptionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    public String authenticate(String username, String password) throws Exception {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        User user = userOpt.get();
        boolean ok = false;
        try {
            ok = passwordEncoder.matches(password, user.getPasswordHash());
        } catch (Exception ignored) {}

        // fallback to SHA-256 hashed password used in seed files
        if (!ok) {
            try {
                ok = EncryptionUtil.hashPassword(password).equals(user.getPasswordHash());
            } catch (Exception ignored) {}
        }

        if (!ok) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return tokenProvider.generateToken(user.getUsername(), user.getRole());
    }
}
