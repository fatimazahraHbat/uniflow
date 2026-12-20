package com.universite.gestion.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.universite.gestion.model.Formation;
import com.universite.gestion.repository.FormationRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationRepository repository;

    public FormationController(FormationRepository repository) {
        this.repository = repository;
    }

    // Lister toutes les formations (ou chercher par titre)
    @GetMapping
    public List<Formation> lister(@RequestParam(required = false) String titre) {
        if (titre != null && !titre.isBlank()) {
            return repository.findByTitreContainingIgnoreCase(titre);
        }
        return repository.findAll();
    }

    // Afficher une formation
    @GetMapping("/{id}")
    public ResponseEntity<Formation> afficher(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Créer une formation
    @PostMapping
    public ResponseEntity<?> creer(@Valid @RequestBody Formation formation) {
        if (repository.existsByTitre(formation.getTitre())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Ce titre de formation existe déjà"));
        }
        formation.setId(null);
        Formation creee = repository.save(formation);
        return ResponseEntity.created(URI.create("/api/formations/" + creee.getId())).body(creee);
    }

    // Modifier une formation
    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(@PathVariable Long id, @Valid @RequestBody Formation donnees) {
        return repository.findById(id)
                .<ResponseEntity<?>>map(formation -> {
                    boolean titreChange = !formation.getTitre().equals(donnees.getTitre());
                    if (titreChange && repository.existsByTitre(donnees.getTitre())) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(Map.of("message", "Ce titre de formation existe déjà"));
                    }
                    formation.setTitre(donnees.getTitre());
                    formation.setDescription(donnees.getDescription());
                    formation.setDureeHeures(donnees.getDureeHeures());
                    return ResponseEntity.ok(repository.save(formation));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Supprimer une formation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}