package com.sidysy.reclamations;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Sans ANTHROPIC_API_KEY, l'application utilise le moteur de règles : les tests ne coûtent rien et ne dépendent pas du réseau. */
@SpringBootTest
@AutoConfigureMockMvc
class ReclamationControllerTest {

    @Autowired MockMvc mvc;

    @Test
    void analyseEtEnregistreUneReclamation() throws Exception {
        mvc.perform(post("/api/reclamations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"auteur\":\"M. Ndiaye\",\"texte\":\"Fuite d'eau, appartement inhabitable, contrat HAB-2022-00789. Aucune réponse à mes relances.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categorie").value("SINISTRE_HABITATION"))
                .andExpect(jsonPath("$.numeroContrat").value("HAB-2022-00789"))
                .andExpect(jsonPath("$.reponseProposee").isNotEmpty());
        mvc.perform(get("/api/reclamations")).andExpect(status().isOk()).andExpect(jsonPath("$[0].auteur").value("M. Ndiaye"));
    }

    @Test
    void refuseUnTexteTropCourt() throws Exception {
        mvc.perform(post("/api/reclamations").contentType(MediaType.APPLICATION_JSON).content("{\"texte\":\"trop court\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void indiqueLeMoteurUtilise() throws Exception {
        mvc.perform(get("/api/statut")).andExpect(jsonPath("$.moteur").exists());
    }
}
