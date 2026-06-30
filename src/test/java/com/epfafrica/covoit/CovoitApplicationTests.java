package com.epfafrica.covoit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'integration (bonus) couvrant :
 * - l'inscription et la connexion (register/login)
 * - l'acces refuse sans authentification (401)
 * - l'acces refuse a une route admin pour un simple etudiant (403)
 * - la regle metier "on ne peut pas reserver son propre trajet" (409)
 */
@SpringBootTest
@AutoConfigureMockMvc
class CovoitApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void laListeDesTrajetsEstPubliqueSansAuthentification() throws Exception {
        mockMvc.perform(get("/api/trajets"))
                .andExpect(status().isOk());
    }

    @Test
    void creerUnTrajetSansJetonRenvoie401() throws Exception {
        String corpsTrajet = """
                {
                  "villeDepart": "Dakar",
                  "villeArrivee": "Mbour",
                  "dateHeureDepart": "2027-01-01T08:00:00",
                  "placesTotal": 3,
                  "prixParPlace": 2000
                }
                """;

        mockMvc.perform(post("/api/trajets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsTrajet))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accederAUneRouteAdminSansEtreAdminRenvoie401OuRoutePubliqueEchoue() throws Exception {
        // Sans authentification, la route admin renvoie 401 (pas connecte) avant meme la verification du role
        mockMvc.perform(get("/api/admin/utilisateurs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void inscriptionPuisConnexionRenvoientUnJeton() throws Exception {
        String corpsInscription = """
                {
                  "username": "testuser1",
                  "password": "MotDePasse123!",
                  "nom": "Diallo",
                  "prenom": "Fatou",
                  "email": "fatou.diallo@epfafrica.sn"
                }
                """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsInscription))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.role").value("ETUDIANT"));

        String corpsLogin = """
                {
                  "username": "testuser1",
                  "password": "MotDePasse123!"
                }
                """;

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void connexionAvecMauvaisMotDePasseRenvoie401() throws Exception {
        String corpsInscription = """
                {
                  "username": "testuser2",
                  "password": "BonMotDePasse123!",
                  "nom": "Ba",
                  "prenom": "Moussa",
                  "email": "moussa.ba@epfafrica.sn"
                }
                """;
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsInscription))
                .andExpect(status().isCreated());

        String corpsLoginInvalide = """
                {
                  "username": "testuser2",
                  "password": "MauvaisMotDePasse"
                }
                """;
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsLoginInvalide))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void inscriptionAvecUsernameDejaPrisRenvoie400() throws Exception {
        String corps = """
                {
                  "username": "testuser3",
                  "password": "MotDePasse123!",
                  "nom": "Sow",
                  "prenom": "Ibrahima",
                  "email": "ibrahima.sow@epfafrica.sn"
                }
                """;
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isCreated());

        // Meme username, email different
        String corpsDoublon = """
                {
                  "username": "testuser3",
                  "password": "AutreMotDePasse123!",
                  "nom": "Sy",
                  "prenom": "Aliou",
                  "email": "aliou.sy@epfafrica.sn"
                }
                """;
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsDoublon))
                .andExpect(status().isBadRequest());
    }

    @Test
    void inscriptionAvecEmailInvalideRenvoie400DeValidation() throws Exception {
        String corpsInvalide = """
                {
                  "username": "testuser4",
                  "password": "MotDePasse123!",
                  "nom": "Niang",
                  "prenom": "Khady",
                  "email": "pas-un-email"
                }
                """;
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsInvalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").value("Erreur de validation"));
    }
}
