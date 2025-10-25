package org.example.presence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;


import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AttestationDto {
    private Long id;
    private String nom;
    private  String prenom;
    private Integer annee;
    private  Double scoreFinal;
    private String status;

}
