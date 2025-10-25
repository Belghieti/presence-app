package org.example.presence.controller;

import org.example.presence.dto.*;
import org.example.presence.entity.Attestation;
import org.example.presence.entity.User;
import org.example.presence.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/sessions/{id}/presence")
    public ResponseEntity<PresenceResponse> validerMaPresence(@PathVariable Long id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(userService.validerMaPresence(id, email));
    }

    @GetMapping("/profil")
    public ResponseEntity<UserDto> getProfil() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(userService.getProfil(email));
    }

    @GetMapping("/historique")
    public ResponseEntity<List<PresenceResponse>> getHistorique() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(userService.getHistorique(email));
    }
    @GetMapping("Session_Encour")
    public ResponseEntity<List<SessionDTO>> getAllSessions() {
        List<SessionDTO> sessions = userService.getAllSessionsEncours();
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/statistiques")
    public ResponseEntity<StatistiqueDTO> getMyStatistiques() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(userService.getMyStatistique(email));
    }
    @GetMapping("presence/{id}")
    public ResponseEntity<PresenceResponse> getPresence(@PathVariable Long id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(userService.getStatutPresence(email,id));
    }
    @PreAuthorize("ADMIN")
    @GetMapping("Mon_Attestation_It_Club")
    public ResponseEntity<AttestationDto>  getMonAttestationItClub() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(userService.getAttestation(email));

    }


}
