package org.example.presence.repository;

import org.example.presence.entity.Presence;
import org.example.presence.entity.Session;
import org.example.presence.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PresenceRepository extends JpaRepository<Presence, Long> {

    List<Presence> findByUser(User user);

    List<Presence> findBySession(Session session);

    Presence findByUserAndSession(User user, Session session);

    List<Presence> findByStatut(String statut);

    boolean existsByUserAndSession(User user, Session session);
}
