package org.example.presence.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une session/séance
 */
@Entity
@Table(name = "sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;

    @Column(name = "heure_fin", nullable = false)
    private LocalTime heureFin;

    @Column(nullable = false, length = 20)
    private String statut = "PLANIFIEE"; // PLANIFIEE, EN_COURS, TERMINEE, ANNULEE

    @Column(nullable = false)
    private boolean forceTerminee = false; // true si admin a forcé la clôture

    @Column(nullable = false)
    private Integer points = 10;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par", nullable = false)
    private User creePar;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Presence> presences = new ArrayList<>();

    // Méthodes utilitaires
    public boolean estEnCours() {
        return "EN_COURS".equals(statut);
    }

    public boolean estTerminee() {
        return "TERMINEE".equals(statut);
    }

    public boolean estPlanifiee() {
        return "PLANIFIEE".equals(statut);
    }

    public void lancer() {
        this.statut = "EN_COURS";
    }

    public void terminer() {
        this.statut = "TERMINEE";
    }

    public void annuler() {
        this.statut = "ANNULEE";
    }

    public int getNombrePresents() {
        return (int) presences.stream()
                .filter(p -> "PRESENT".equals(p.getStatut()))
                .count();
    }
}