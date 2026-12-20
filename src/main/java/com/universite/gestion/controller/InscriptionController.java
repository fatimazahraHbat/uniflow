package com.universite.gestion.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.universite.gestion.dto.InscriptionRequest;
import com.universite.gestion.model.Etudiant;
import com.universite.gestion.model.Formation;
import com.universite.gestion.model.Inscription;
import com.universite.gestion.model.StatutInscription;
import com.universite.gestion.repository.EtudiantRepository;
import com.universite.gestion.repository.FormationRepository;
import com.universite.gestion.repository.InscriptionRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class InscriptionController {

    private final InscriptionRepository inscriptions;
    private final EtudiantRepository etudiants;
    private final FormationRepository formations;

    public InscriptionController(InscriptionRepository inscriptions,
            EtudiantRepository etudiants,
            FormationRepository formations) {
        this.inscriptions = inscriptions;
        this.etudiants = etudiants;
        this.formations = formations;
    }

    // Lister les inscriptions, avec filtres optionnels
    @GetMapping("/inscriptions")
    public List<Inscription> lister(@RequestParam(required = false) Long etudiantId,
            @RequestParam(required = false) Long formationId,
            @RequestParam(required = false) StatutInscription statut) {
        if (etudiantId != null) {
            return inscriptions.findByEtudiantId(etudiantId);
        }
        if (formationId != null) {
            return inscriptions.findByFormationId(formationId);
        }
        if (statut != null) {
            return inscriptions.findByStatut(statut);
        }
        return inscriptions.findAll();
    }

    // Afficher une inscription
    @GetMapping("/inscriptions/{id}")
    public ResponseEntity<Inscription> afficher(@PathVariable Long id) {
        return inscriptions.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Inscrire un étudiant à une formation
    @PostMapping("/inscriptions")
    public ResponseEntity<?> inscrire(@Valid @RequestBody InscriptionRequest demande) {
        Optional<Etudiant> etudiant = etudiants.findById(demande.etudiantId());
        if (etudiant.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Étudiant introuvable"));
        }
        Optional<Formation> formation = formations.findById(demande.formationId());
        if (formation.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Formation introuvable"));
        }
        if (inscriptions.existsByEtudiantIdAndFormationId(demande.etudiantId(), demande.formationId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "L'étudiant est déjà inscrit à cette formation"));
        }
        Inscription creee = inscriptions.save(new Inscription(etudiant.get(), formation.get()));
        return ResponseEntity.created(URI.create("/api/inscriptions/" + creee.getId())).body(creee);
    }

    // Changer le statut d'une inscription (EN_COURS, VALIDEE, ANNULEE)
    @PatchMapping("/inscriptions/{id}/statut")
    public ResponseEntity<Inscription> changerStatut(@PathVariable Long id,
            @RequestParam StatutInscription statut) {
        return inscriptions.findById(id)
                .map(inscription -> {
                    inscription.setStatut(statut);
                    return ResponseEntity.ok(inscriptions.save(inscription));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Supprimer une inscription
    @DeleteMapping("/inscriptions/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!inscriptions.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        inscriptions.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Recherche : les étudiants inscrits à une formation
    @GetMapping("/formations/{formationId}/etudiants")
    public ResponseEntity<List<Etudiant>> etudiantsDeLaFormation(@PathVariable Long formationId) {
        if (!formations.existsById(formationId)) {
            return ResponseEntity.notFound().build();
        }
        List<Etudiant> resultat = inscriptions.findByFormationId(formationId).stream()
                .map(Inscription::getEtudiant)
                .toList();
        return ResponseEntity.ok(resultat);
    }
}