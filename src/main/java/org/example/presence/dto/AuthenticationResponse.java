package org.example.presence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthenticationResponse {
    private String token;
    private String email;
    private String role;
    private String nom;
    private String prenom;
}
