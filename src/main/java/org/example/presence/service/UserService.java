package org.example.presence.service;

import jakarta.transaction.Transactional;
import org.example.presence.dto.*;
import org.example.presence.entity.*;
import org.example.presence.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final PresenceRepository presenceRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final StatistiqueRepository statistiqueRepository;
    private final AttestationRepository  attestationRepository;

    public UserService(PresenceRepository presenceRepository,
                       SessionRepository sessionRepository,
                       UserRepository userRepository,
                       StatistiqueRepository statistiqueRepository,
                       AttestationRepository attestationRepository

    ) {
        this.presenceRepository = presenceRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.statistiqueRepository = statistiqueRepository;
        this.attestationRepository = attestationRepository;
    }

    // ✅ 1. Valider sa présence pour une session
    public PresenceResponse validerMaPresence(Long sessionId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée."));

        // 🔹 Vérification de l’état de la session
        if (!"EN_COURS".equalsIgnoreCase(session.getStatut())) {
            throw new RuntimeException("Impossible de valider la présence : la session n'est pas en cours.");
        }

        // 🔹 Vérifier si déjà présent
        boolean dejaPresent = presenceRepository.existsByUserAndSession(user, session);
        if (dejaPresent) {
            throw new RuntimeException("Votre présence est déjà validée pour cette session.");
        }

        // 🔹 Calcul du retard
        LocalTime maintenant = LocalTime.now();
        boolean estEnRetard = maintenant.isAfter(session.getHeureDebut().plusMinutes(10)); // exemple : plus de 10min de retard

        // 🔹 Création de la présence
        Presence presence = new Presence();
        presence.setSession(session);
        presence.setUser(user);
        presence.setHeureValidation(LocalDateTime.now());
        presence.setStatut(estEnRetard ? "RETARD" : "PRESENT");
        presence.calculerPoints();
        presenceRepository.save(presence);

        // 🔹 Mise à jour de la statistique
        Statistique statistique = statistiqueRepository.findByUser(user)
                .orElseGet(() -> {
                    Statistique s = new Statistique();
                    s.setUser(user);
                    s.setTotalPresences(0);
                    s.setTotalAbsences(0);
                    s.setTotalRetards(0);
                    s.setTauxPresence(0.0);
                    return s;
                });

        if (estEnRetard) {
            statistique.incrementerRetard();
        } else {
            statistique.incrementerPresence();
        }

        statistiqueRepository.save(statistique);

        // 🔹 Retour de la réponse
        return new PresenceResponse(
                presence.getId(),
                session.getTitre(),
                presence.getStatut(),
                presence.getPoints(),
                session.getDate().toString()
        );
    }

    // ✅ 2. Voir son profil
    public UserDto getProfil(String userEmail) {
        User user=userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));
        UserDto dto = new UserDto();
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setScore(user.getScore());
        return dto;
    }

    // ✅ 3. Voir son historique de présences
    public List<PresenceResponse> getHistorique(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));

        return presenceRepository.findByUser(user).stream()
                .map(p -> new PresenceResponse(
                        p.getId(),
                        p.getSession().getTitre(),
                        p.getStatut(),
                        p.getPoints(),
                        p.getSession().getDate().toString()
                ))
                .collect(Collectors.toList());
    }

    // ✅ 4. Récupérer les sessions en cours
    public List<SessionDTO> getAllSessionsEncours() {
        LocalDate aujourdHui = LocalDate.now();
        LocalTime maintenant = LocalTime.now();

        List<Session> sessions = sessionRepository.findAll().stream()
                .filter(s -> {
                    boolean enCoursParHeure =
                            s.getDate().isEqual(aujourdHui)
                                    && !maintenant.isBefore(s.getHeureDebut())
                                    && !maintenant.isAfter(s.getHeureFin());
                    return "EN_COURS".equalsIgnoreCase(s.getStatut()) || enCoursParHeure;
                })
                .collect(Collectors.toList());

        return sessions.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private SessionDTO mapToDTO(Session session) {
        SessionDTO dto = new SessionDTO();
        dto.setId(session.getId());
        dto.setTitre(session.getTitre());
        dto.setDescription(session.getDescription());
        dto.setDate(session.getDate());
        dto.setHeureDebut(session.getHeureDebut());
        dto.setHeureFin(session.getHeureFin());
        dto.setStatut(session.getStatut());
        dto.setPoints(session.getPoints());
        return dto;
    }

    // ✅ 5. Obtenir les statistiques d’un utilisateur connecté
    public StatistiqueDTO getMyStatistique(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email : " + email));

       Optional <Statistique> statistique = statistiqueRepository.findByUser(user);
        StatistiqueDTO dto = new StatistiqueDTO();

        if(statistique.isPresent()) {
            Statistique statistique1 = statistique.get();
            dto.setUserName(user.getNom());
            dto.setTotalPresences(statistique1.getTotalPresences());
            dto.setTotalAbsences(statistique1.getTotalAbsences());
            dto.setTotalRetards(statistique1.getTotalRetards());
            dto.setTauxPresence(statistique1.getTauxPresence());
            dto.setDerniereMiseAJour(statistique1.getDerniereMiseAJour());
        }else {
            dto.setUserName(user.getNom());
            dto.setTotalPresences(0);
            dto.setTotalAbsences(0);
            dto.setTotalRetards(0);
            dto.setTauxPresence(0.0);
            dto.setDerniereMiseAJour(null);
        }

        return dto;
    }
    //get statut presence
    public PresenceResponse getStatutPresence(String email , Long sessionId){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email : " + email));
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée."));
        // 🔹 Vérification de l’état de la session
        if (!"EN_COURS".equalsIgnoreCase(session.getStatut())) {
            throw new RuntimeException("Impossible de valider la présence : la session n'est pas en cours.");
        }

        // 🔹 Vérifier si déjà présent
        boolean dejaPresent = presenceRepository.existsByUserAndSession(user, session);
        Presence presence = new Presence();
        if (dejaPresent) {
            return new PresenceResponse(
                    presence.getId(),
                    session.getTitre(),
                    presence.getStatut(),
                    presence.getPoints(),
                    session.getDate().toString()
            );
        }
        return null;
    }
    // avoir attestation
    @Transactional
    public AttestationDto getAttestation (String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l' : " + email));

        Statistique statistique =statistiqueRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l' : " + email));


        // Vérifier le score
        if (statistique.getTauxPresence() < 100) {
            throw new RuntimeException("Taux presence  insuffisant pour télécharger une attestation (score actuel : " + user.getScore() + ")");
        }
        Attestation attestation = new Attestation();
        // Créer une nouvelle attestation
        attestation = new Attestation();
        attestation.setUser(user);
        attestation.setAnnee(LocalDateTime.now().getYear());
        attestation.setScoreFinal( statistique.getTauxPresence());
        attestation.setStatut("GENEREE");
        attestation.setPdfPath("/attestations/" + attestation.getNomFichier());
        attestationRepository.save(attestation);
        attestation.marquerCommeTelechargee();
        attestationRepository.save(attestation);
        // Mettre à jour le statut (ex: TELECHARGEE)
        attestation.marquerCommeTelechargee();
        attestationRepository.save(attestation);

        // Conversion vers DTO
        return new AttestationDto(
                attestation.getId(),
                attestation.getUser().getNom(),
                attestation.getUser().getPrenom(),
                attestation.getAnnee(),
                attestation.getScoreFinal(),
                attestation.getStatut()
        );
    }
}
