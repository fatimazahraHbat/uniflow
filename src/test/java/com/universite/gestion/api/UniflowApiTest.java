package com.universite.gestion.api;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UniflowApiTest {

    @Autowired
    private MockMvc mvc;

    // Valeur unique pour éviter les conflits entre les tests
    private String unique() {
        return String.valueOf(System.nanoTime());
    }

    private long creer(String url, String json) throws Exception {
        MvcResult resultat = mvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(resultat.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private long creerEtudiant(String nom) throws Exception {
        return creer("/api/etudiants",
                "{\"nom\":\"" + nom + "\",\"email\":\"" + unique() + "@uniflow.ma\"}");
    }

    private long creerFormation(String titre) throws Exception {
        return creer("/api/formations",
                "{\"titre\":\"" + titre + "\",\"description\":\"Test\",\"dureeHeures\":30}");
    }

    @Test
    void crudFormation() throws Exception {
        String titre = "DevOps " + unique();
        long id = creerFormation(titre);

        mvc.perform(get("/api/formations/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value(titre));

        mvc.perform(get("/api/formations").param("titre", "devops"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].titre", hasItem(titre)));

        mvc.perform(delete("/api/formations/" + id))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/formations/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void formationInvalideRetourne400() throws Exception {
        mvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titre\":\"Java " + unique() + "\",\"dureeHeures\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La durée doit être positive"));
    }

    @Test
    void titreEnDoubleRetourne409() throws Exception {
        String titre = "Docker " + unique();
        creerFormation(titre);

        mvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titre\":\"" + titre + "\",\"dureeHeures\":10}"))
                .andExpect(status().isConflict());
    }

    @Test
    void parcoursCompletDInscription() throws Exception {
        long etudiantId = creerEtudiant("Sara");
        long formationId = creerFormation("Kubernetes " + unique());
        String demande = "{\"etudiantId\":" + etudiantId + ",\"formationId\":" + formationId + "}";

        // 201 : inscription créée avec le statut EN_COURS
        long inscriptionId = creer("/api/inscriptions", demande);
        mvc.perform(get("/api/inscriptions/" + inscriptionId))
                .andExpect(jsonPath("$.statut").value("EN_COURS"));

        // 409 : double inscription refusée
        mvc.perform(post("/api/inscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(demande))
                .andExpect(status().isConflict());

        // Recherche des étudiants par formation
        mvc.perform(get("/api/formations/" + formationId + "/etudiants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Sara"));

        // Changement de statut
        mvc.perform(patch("/api/inscriptions/" + inscriptionId + "/statut").param("statut", "VALIDEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("VALIDEE"));

        // 400 : statut inconnu
        mvc.perform(patch("/api/inscriptions/" + inscriptionId + "/statut").param("statut", "INCONNU"))
                .andExpect(status().isBadRequest());

        // 409 : impossible de supprimer un étudiant qui a des inscriptions
        mvc.perform(delete("/api/etudiants/" + etudiantId))
                .andExpect(status().isConflict());
    }

    @Test
    void inscriptionAvecEtudiantInexistantRetourne404() throws Exception {
        long formationId = creerFormation("Git " + unique());

        mvc.perform(post("/api/inscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"etudiantId\":999999,\"formationId\":" + formationId + "}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Étudiant introuvable"));
    }

    @Test
    void rechercheDesEtudiantsParNom() throws Exception {
        String nom = "Zineb" + unique();
        creerEtudiant(nom);

        mvc.perform(get("/api/etudiants").param("nom", nom.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value(nom));
    }
        @Test
    void documentationOpenApiDisponible() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("UniFlow API"));
    }
}