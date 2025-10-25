package org.example.presence.controller;

import org.example.presence.dto.PresenceDTO;
import org.example.presence.dto.SessionDTO;
import org.example.presence.dto.StatistiqueDTO;
import org.example.presence.entity.Presence;
import org.example.presence.entity.Session;
import org.example.presence.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/sessions")
    public ResponseEntity<Session> createSession(@RequestBody Session session) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(adminService.createSession(session, adminEmail));
    }

    @PostMapping("/sessions/{id}/lancer")
    public ResponseEntity<SessionDTO> lancerSession(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.lancerSession(id));
    }

    @PostMapping("/presences/{id}/valider")
    public ResponseEntity<PresenceDTO> validerPresence(@PathVariable Long id) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(adminService.validerPresence(id, adminEmail));
    }

    @PostMapping("/sessions/{id}/terminer")
    public ResponseEntity<SessionDTO> terminerSession(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.terminerSession(id));
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<SessionDTO>> getAllSessions() {
        return ResponseEntity.ok(adminService.getAllSessions());
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<SessionDTO> getSessionById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getSessionById(id));
    }

    // ✅ Clôturer une session et marquer les absents
    @PostMapping("/sessions/{id}/cloturer")
    public ResponseEntity<String> cloturerSession(@PathVariable Long id) {
        adminService.cloturerSession(id);
        return ResponseEntity.ok("✅ Session clôturée et absents marqués avec succès !");
    }

    @GetMapping("/users/statistiques")
    public ResponseEntity<List<StatistiqueDTO>> getAllUserStats() {
        return ResponseEntity.ok(adminService.getAllUserStatistics());
    }
}
