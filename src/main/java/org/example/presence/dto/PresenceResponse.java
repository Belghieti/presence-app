package org.example.presence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PresenceResponse {
    private Long id;
    private String sessionTitre;
    private String statut;
    private int points;
    private String dateSession;
}
