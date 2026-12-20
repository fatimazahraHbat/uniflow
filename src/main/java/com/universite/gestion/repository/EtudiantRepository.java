package com.universite.gestion.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.universite.gestion.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByEmail(String email);

    List<Etudiant> findByNomContainingIgnoreCase(String nom);
}