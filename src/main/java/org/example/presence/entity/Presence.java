package org.example.presence.entity;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entité représentant une présence validée
 */
@Entity
@Table(name = "presences")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Presence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    @Column(nullable = false, length = 20)
    private String statut = "PRESENT"; // PRESENT, ABSENT, RETARD, JUSTIFIE

    @CreationTimestamp
    @Column(name = "heure_validation", nullable = false)
    private LocalDateTime heureValidation;

    @Column(nullable = false)
    private Integer points = 0;

    @Column(length = 500)
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valide_par")
    private User validePar;

    // Méthodes utilitaires
    public void calculerPoints() {
        switch (statut) {
            case "PRESENT":
                this.points = 10;
                break;
            case "RETARD":
                this.points = 5;
                break;
            case "JUSTIFIE":
                this.points = 0;
                break;
            case "ABSENT":
                this.points = -5;
                break;
            default:
                this.points = 0;
        }
    }

    public boolean estPresent() {
        return "PRESENT".equals(statut);
    }

    public boolean estAbsent() {
        return "ABSENT".equals(statut);
    }

    public boolean estEnRetard() {
        return "RETARD".equals(statut);
    }

    public boolean isPresent() {
        return statut.equals("PRESENT");
    }
}