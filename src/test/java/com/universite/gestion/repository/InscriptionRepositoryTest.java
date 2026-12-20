package com.universite.gestion.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import com.universite.gestion.model.Etudiant;
import com.universite.gestion.model.Formation;
import com.universite.gestion.model.Inscription;
import com.universite.gestion.model.StatutInscription;

@DataJpaTest
@ActiveProfiles("test")
class InscriptionRepositoryTest {

    @Autowired
    private InscriptionRepository inscriptions;

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private FormationRepository formations;

    private Etudiant creerEtudiant(String nom, String email) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(nom);
        etudiant.setEmail(email);
        return etudiants.save(etudiant);
    }

    @Test
    void nouvelleInscriptionEstEnCours() {
        Etudiant sara = creerEtudiant("Sara", "sara@uniflow.ma");
        Formation java = formations.save(new Formation("Java", "Bases", 20));

        Inscription inscription = inscriptions.save(new Inscription(sara, java));

        assertThat(inscription.getId()).isNotNull();
        assertThat(inscription.getStatut()).isEqualTo(StatutInscription.EN_COURS);
        assertThat(inscription.getDateInscription()).isNotNull();
    }

    @Test
    void trouveLesInscriptionsDUneFormation() {
        Etudiant sara = creerEtudiant("Sara", "sara@uniflow.ma");
        Etudiant omar = creerEtudiant("Omar", "omar@uniflow.ma");
        Formation java = formations.save(new Formation("Java", "Bases", 20));
        inscriptions.save(new Inscription(sara, java));
        inscriptions.save(new Inscription(omar, java));

        assertThat(inscriptions.findByFormationId(java.getId())).hasSize(2);
        assertThat(inscriptions.existsByEtudiantIdAndFormationId(sara.getId(), java.getId())).isTrue();
    }

    @Test
    void refuseUneDoubleInscription() {
        Etudiant sara = creerEtudiant("Sara", "sara@uniflow.ma");
        Formation java = formations.save(new Formation("Java", "Bases", 20));
        inscriptions.saveAndFlush(new Inscription(sara, java));

        assertThrows(DataIntegrityViolationException.class,
                () -> inscriptions.saveAndFlush(new Inscription(sara, java)));
    }
}