package org.example.presence.dto;

import lombok.Data;

@Data
public class PresenceDTO {
    private Long id;
    private String statut;      // PRESENT, ABSENT, etc.
    private String userNom;     // Nom complet de l’utilisateur
    private String sessionTitre; // Titre de la session
    private Integer points;     // Points obtenus pour la session
}
