package com.universite.gestion.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.universite.gestion.model.Inscription;
import com.universite.gestion.model.StatutInscription;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByEtudiantIdAndFormationId(Long etudiantId, Long formationId);

    List<Inscription> findByEtudiantId(Long etudiantId);

    List<Inscription> findByFormationId(Long formationId);

    List<Inscription> findByStatut(StatutInscription statut);
}