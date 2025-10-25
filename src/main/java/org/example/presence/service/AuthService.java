package org.example.presence.service;

import org.example.presence.dto.AuthenticationRequest;
import org.example.presence.dto.AuthenticationResponse;
import org.example.presence.dto.RegisterRequest;
import org.example.presence.entity.Role;
import org.example.presence.entity.User;
import org.example.presence.repository.UserRepository;
import org.example.presence.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // 🔹 Inscription
    public AuthenticationResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé");
        }

        User user = new User();
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setIsActive(true);
        user.setScore(0);

        userRepository.save(user);

        Map<String, Object> claims = Map.of(
                "role", "ROLE_" + user.getRole().name()  // ex: ROLE_ADMIN ou ROLE_USER
        );

        String token = jwtService.generateToken(user.getEmail(), claims);


        return new AuthenticationResponse(
                token,
                user.getEmail(),
                user.getRole().name(),
                user.getNom(),
                user.getPrenom()
        );
    }

    // 🔹 Connexion
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Mot de passe incorrect");
        }

        if (!user.getIsActive()) {
            throw new RuntimeException("Compte bloqué");
        }

        // Ajouter le rôle dans le token
        Map<String, Object> claims = Map.of(
                "role", "ROLE_" + user.getRole().name() // ex: ROLE_ADMIN ou ROLE_USER
        );

        String token = jwtService.generateToken(user.getEmail(), claims);

        return new AuthenticationResponse(
                token,
                user.getEmail(),
                user.getRole().name(),
                user.getNom(),
                user.getPrenom()
        );
    }
    public AuthenticationResponse registerAdmin(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé");
        }

        User user = new User();
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ADMIN); // 👈 rôle ADMIN
        user.setIsActive(true);
        user.setScore(0);

        userRepository.save(user);

        Map<String, Object> claims = Map.of(
                "role", "ROLE_" + user.getRole().name()
        );

        String token = jwtService.generateToken(user.getEmail(), claims);

        return new AuthenticationResponse(
                token,
                user.getEmail(),
                user.getRole().name(),
                user.getNom(),
                user.getPrenom()
        );
    }

}
