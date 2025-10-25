package org.example.presence.repository;

import org.example.presence.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    Optional<Session> findById(Long id);

    List<Session> findByStatut(String statut);

    List<Session> findByDate(LocalDate date);

    List<Session> findByStatutIn(List<String> statuts);
}
