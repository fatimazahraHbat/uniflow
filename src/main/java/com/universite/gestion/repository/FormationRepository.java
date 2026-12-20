package com.universite.gestion.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.universite.gestion.model.Formation;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    boolean existsByTitre(String titre);

    List<Formation> findByTitreContainingIgnoreCase(String titre);
}