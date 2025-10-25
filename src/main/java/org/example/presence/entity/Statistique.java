package org.example.presence.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entité représentant les statistiques d'un utilisateur
 */
@Entity
@Table(name = "statistiques")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Statistique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "total_presences", nullable = false)
    private Integer totalPresences = 0;

    @Column(name = "total_absences", nullable = false)
    private Integer totalAbsences = 0;

    @Column(name = "total_retards", nullable = false)
    private Integer totalRetards = 0;

    @Column(name = "taux_presence", nullable = false)
    private Double tauxPresence = 0.0;

    @UpdateTimestamp
    @Column(name = "derniere_mise_a_jour")
    private LocalDateTime derniereMiseAJour;

    // Méthodes utilitaires
    public void calculerTauxPresence() {
        int total = totalPresences + totalAbsences;
        if (total > 0) {
            this.tauxPresence = (totalPresences * 100.0) / total;
        } else {
            this.tauxPresence = 0.0;
        }
    }

    public void incrementerPresence() {
        this.totalPresences++;
        calculerTauxPresence();
    }

    public void incrementerAbsence() {
        this.totalAbsences++;
        calculerTauxPresence();
    }

    public void incrementerRetard() {
        this.totalRetards++;
    }

    public int getTotalSessions() {
        return totalPresences + totalAbsences;
    }

    public boolean estAssidu() {
        return tauxPresence >= 90.0;
    }
}