package org.example.presence.repository;

import org.example.presence.entity.Attestation;
import org.example.presence.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttestationRepository extends JpaRepository<Attestation, Long> {

    List<Attestation> findByUser(User user);

    Optional<Attestation> findByUserAndAnnee(User user, Integer annee);
}
