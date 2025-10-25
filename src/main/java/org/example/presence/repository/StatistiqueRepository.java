package org.example.presence.repository;

import org.example.presence.entity.Statistique;
import org.example.presence.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatistiqueRepository extends JpaRepository<Statistique, Long> {

    Optional<Statistique> findByUser(User user);
}
