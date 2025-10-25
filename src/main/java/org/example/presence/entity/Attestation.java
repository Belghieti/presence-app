package org.example.presence.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entité représentant une attestation de présence
 */
@Entity
@Table(name = "attestations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attestation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer annee;

    @Column(name = "score_final", nullable = false)
    private Double scoreFinal;

    @Column(name = "pdf_path", length = 500)
    private String pdfPath;

    @CreationTimestamp
    @Column(name = "date_generation", nullable = false, updatable = false)
    private LocalDateTime dateGeneration;

    @Column(nullable = false, length = 20)
    private String statut = "GENEREE"; // GENEREE, ENVOYEE, TELECHARGEE

    // Méthodes utilitaires
    public boolean estEligible() {
        return scoreFinal >= 10;
    }

    public void marquerCommeEnvoyee() {
        this.statut = "ENVOYEE";
    }

    public void marquerCommeTelechargee() {
        this.statut = "TELECHARGEE";
    }

    public String getNomFichier() {
        return "attestation_" + user.getId() + "_" + annee + ".pdf";
    }
}