package org.example.presence.service;

import jakarta.transaction.Transactional;
import org.example.presence.dto.PresenceDTO;
import org.example.presence.dto.SessionDTO;
import org.example.presence.dto.StatistiqueDTO;
import org.example.presence.entity.Presence;
import org.example.presence.entity.Session;
import org.example.presence.entity.Statistique;
import org.example.presence.entity.User;
import org.example.presence.repository.PresenceRepository;
import org.example.presence.repository.SessionRepository;
import org.example.presence.repository.StatistiqueRepository;
import org.example.presence.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final PresenceRepository presenceRepository;
    private final StatistiqueRepository statistiqueRepository;

    public AdminService(UserRepository userRepository, SessionRepository sessionRepository,
                        PresenceRepository presenceRepository, StatistiqueRepository statistiqueRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.presenceRepository = presenceRepository;
        this.statistiqueRepository = statistiqueRepository;
    }

    // ✅ Créer une session
    public Session createSession(Session session, String adminEmail) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé."));

        Optional<Session> existing = sessionRepository.findAll().stream()
                .filter(s -> s.getTitre().equalsIgnoreCase(session.getTitre())
                        && s.getDate().equals(session.getDate())
                        && s.getHeureDebut().equals(session.getHeureDebut()))
                .findFirst();

        if (existing.isPresent()) {
            throw new RuntimeException("Une session similaire existe déjà à cette date et heure.");
        }

        session.setCreePar(admin);
        session.setStatut("PLANIFIEE");
        return sessionRepository.save(session);
    }

    // ✅ Lancer une session
    public SessionDTO lancerSession(Long id) {
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session non trouvée."));

        if ("EN_COURS".equalsIgnoreCase(session.getStatut())) {
            throw new RuntimeException("La session est déjà en cours.");
        }
        if ("TERMINEE".equalsIgnoreCase(session.getStatut()) || "ANNULEE".equalsIgnoreCase(session.getStatut())) {
            throw new RuntimeException("Impossible de lancer cette session.");
        }

        session.lancer();
        sessionRepository.save(session);
        return mapToDTO(session);
    }

    // ✅ Valider une présence
    public PresenceDTO validerPresence(Long presenceId, String adminEmail) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé."));

        Presence presence = presenceRepository.findById(presenceId)
                .orElseThrow(() -> new RuntimeException("Présence non trouvée."));

        Session session = presence.getSession();
        if (!"EN_COURS".equalsIgnoreCase(session.getStatut())) {
            throw new RuntimeException("Impossible de valider : session non en cours.");
        }
        if ("PRESENT".equalsIgnoreCase(presence.getStatut())) {
            throw new RuntimeException("Présence déjà validée.");
        }

        presence.setStatut("PRESENT");
        presence.calculerPoints();
        presenceRepository.save(presence);
        return mapToDTO(presence);
    }

    // ✅ Terminer une session
    public SessionDTO terminerSession(Long id) {
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session non trouvée."));

        if ("PLANIFIEE".equalsIgnoreCase(session.getStatut()) ||
                "ANNULEE".equalsIgnoreCase(session.getStatut()) ||
                "TERMINEE".equalsIgnoreCase(session.getStatut())) {
            throw new RuntimeException("Impossible de terminer cette session.");
        }

        session.terminer();
        sessionRepository.save(session);
        return mapToDTO(session);
    }

    // ✅ Récupérer toutes les sessions
    public List<SessionDTO> getAllSessions() {
        LocalDateTime now = LocalDateTime.now();
        return sessionRepository.findAll().stream()
                .peek(session -> {
                    LocalDateTime debut = LocalDateTime.of(session.getDate(), session.getHeureDebut());
                    LocalDateTime fin = LocalDateTime.of(session.getDate(), session.getHeureFin());

                    if (!"ANNULEE".equalsIgnoreCase(session.getStatut()) && !"TERMINEE".equalsIgnoreCase(session.getStatut())) {
                        if (now.isBefore(debut)) session.setStatut("PLANIFIEE");
                        else if (now.isAfter(debut) && now.isBefore(fin)) session.setStatut("EN_COURS");
                        else if (now.isAfter(fin)){ session.setStatut("TERMINEE");}
                        sessionRepository.save(session);
                        if(session.getStatut().equals("TERMINEE")) {
                            marquerAbsents(session);
                        }
                    }
                })
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public SessionDTO getSessionById(Long id) {
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session non trouvée avec l'ID : " + id));
        return mapToDTO(session);
    }

    // ✅ Clôturer une session et marquer absents
    @Transactional
    public void cloturerSession(Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée avec l'ID : " + sessionId));

        if ("TERMINEE".equalsIgnoreCase(session.getStatut())) {
            throw new RuntimeException("Cette session est déjà terminée !");
        }

        session.setStatut("TERMINEE");
        session.setForceTerminee(true);
        sessionRepository.save(session);

        marquerAbsents(session);
    }

    private void marquerAbsents(Session session) {
        List<User> allUsers = userRepository.findAll();

        for (User user : allUsers) {
            if(!user.isAdmin()) {
                boolean dejaPresent = presenceRepository.existsByUserAndSession(user, session);

                if (!dejaPresent) {
                    Presence absence = new Presence();
                    absence.setUser(user);
                    absence.setSession(session);
                    absence.setStatut("ABSENT");
                    absence.setHeureValidation(LocalDateTime.now());
                    absence.calculerPoints();
                    presenceRepository.save(absence);

                    user.incrementerAbsences();
                    userRepository.save(user);

                    Statistique stat = statistiqueRepository.findByUser(user)
                            .orElseGet(() -> {
                                Statistique s = new Statistique();
                                s.setUser(user);
                                s.setTotalPresences(0);
                                s.setTotalAbsences(0);
                                s.setTotalRetards(0);
                                s.setTauxPresence(0.0);
                                return s;
                            });
                    stat.incrementerAbsence();
                    statistiqueRepository.save(stat);
                }
            }
        }
    }

    // ✅ Récupérer statistiques utilisateurs
    public List<StatistiqueDTO> getAllUserStatistics() {
        return userRepository.findAll().stream()
                .map(user -> {
                    Statistique stat = statistiqueRepository.findByUser(user)
                            .orElse(new Statistique());
                    StatistiqueDTO dto = new StatistiqueDTO();
                    dto.setUserName(user.getNomComplet());
                    dto.setTotalPresences(stat.getTotalPresences());
                    dto.setTotalAbsences(stat.getTotalAbsences());
                    dto.setTotalRetards(stat.getTotalRetards());
                    dto.setTauxPresence(stat.getTauxPresence());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // 🔹 Mappage Session -> DTO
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
        dto.setCreeParNom(session.getCreePar().getNomComplet());
        return dto;
    }

    // 🔹 Mappage Presence -> DTO
    private PresenceDTO mapToDTO(Presence presence) {
        PresenceDTO dto = new PresenceDTO();
        dto.setId(presence.getId());
        dto.setStatut(presence.getStatut());
        dto.setUserNom(presence.getUser().getNomComplet());
        dto.setSessionTitre(presence.getSession().getTitre());
        dto.setPoints(presence.getPoints());
        return dto;
    }
}
