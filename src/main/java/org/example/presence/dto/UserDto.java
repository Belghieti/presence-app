package org.example.presence.dto;

import lombok.Data;
import org.example.presence.entity.Role;

@Data
public class UserDto {
    private String nom;
    private String prenom;
    private String email;
    private Role role = Role.USER;
    private Integer score;
}
