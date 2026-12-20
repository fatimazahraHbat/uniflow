package com.universite.gestion.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.universite.gestion.model.Formation;

@DataJpaTest
@ActiveProfiles("test")
class FormationRepositoryTest {

    @Autowired
    private FormationRepository repository;

    @Test
    void enregistreUneFormationEtVerifieLeTitre() {
        repository.save(new Formation("Java Avancé", "Programmation Java", 40));

        assertThat(repository.existsByTitre("Java Avancé")).isTrue();
        assertThat(repository.existsByTitre("Python")).isFalse();
    }

    @Test
    void chercheParTitreSansTenirCompteDeLaCasse() {
        repository.save(new Formation("Java Avancé", "Programmation Java", 40));
        repository.save(new Formation("DevOps", "CI/CD et Kubernetes", 30));

        List<Formation> resultat = repository.findByTitreContainingIgnoreCase("java");

        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).getTitre()).isEqualTo("Java Avancé");
    }
}