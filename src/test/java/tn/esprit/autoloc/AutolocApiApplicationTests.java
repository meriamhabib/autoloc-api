package tn.esprit.autoloc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:autoloc;MODE=MySQL",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class AutolocApiApplicationTests {
    private MockMvc mvc;

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void journalisationServices(CapturedOutput output) throws Exception {
        mvc.perform(get("/clients")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/clients/9999")).andExpect(status().isNotFound());

        var traces = output.getAll().lines()
                .filter(line -> line.contains("[AOP]") && line.contains("ClientServiceImpl."))
                .map(line -> line.substring(line.indexOf("[AOP] ") + 6).split(" [|] ", 3))
                .map(parts -> parts[0] + " " + parts[1])
                .toList();
        org.assertj.core.api.Assertions.assertThat(traces).containsExactly(
                "@Before ClientServiceImpl.findAll",
                "@AfterReturning ClientServiceImpl.findAll",
                "@After ClientServiceImpl.findAll",
                "@Around ClientServiceImpl.findAll",
                "@Before ClientServiceImpl.findById",
                "@AfterThrowing ClientServiceImpl.findById",
                "@After ClientServiceImpl.findById",
                "@Around ClientServiceImpl.findById");
        org.assertj.core.api.Assertions.assertThat(output.getAll())
                .contains("@AfterThrowing | ClientServiceImpl.findById | ResourceNotFoundException");
    }

    @BeforeEach
    void setup(@Autowired WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void erreursHttp() throws Exception {
        mvc.perform(post("/paiements").contentType("application/json").content("{}"))
                .andExpect(status().isMethodNotAllowed()).andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.statut").value(405));
        mvc.perform(get("/contrats/echeance")).andExpect(status().isBadRequest());
        mvc.perform(get("/contrats/echeance?nHeures=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/contrats/echeance?nHeures=abc")).andExpect(status().isBadRequest());
        mvc.perform(post("/clients").contentType("application/json").content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/contrats").contentType("application/json").content("""
                {"idContrat":5,"dateSignature":"2026-11-02","montantTotal":480,"valide":true}
                """)).andExpect(status().isBadRequest());
    }

    @Test
    void disponibiliteEtRequetesContrats(@Autowired IAgenceRepository agences,
            @Autowired IVehiculeRepository vehicules, @Autowired IReservationRepository reservations,
            @Autowired IContratRepository contrats) throws Exception {
        Agence agence = new Agence();
        agence.setNom("Centre");
        agence.setVille("Tunis");
        agence.setAdresse("Centre");
        agence.setTelephone("22000000");
        agences.save(agence);
        Vehicule v = new Vehicule();
        v.setAgence(agence);
        v.setImmatriculation("123TU456");
        v.setMarque("Test");
        v.setModele("SUV");
        v.setCategorie(CategorieVehicule.SUV);
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setTarifJournalier(java.math.BigDecimal.TEN);
        vehicules.save(v);
        LocalDate jour = LocalDate.now();
        String url = "/reservations/vehicules-disponibles?ville=Tunis&categorie=SUV&dateDebut="
                + jour + "&dateFin=" + jour.plusDays(1);
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$[0].immatriculation").value("123TU456"));
        Contrat c = new Contrat();
        c.setValide(true);
        c.setMontantTotal(java.math.BigDecimal.TEN);
        c.setDateSignature(jour);
        contrats.save(c);
        Reservation r = new Reservation();
        r.setDateDebut(jour.minusDays(1));
        r.setDateFin(jour);
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setVehicule(v);
        r.setContrat(c);
        reservations.saveAndFlush(r);
        mvc.perform(get(url)).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/contrats/agences-montant-superieur?montant=9")).andExpect(jsonPath("$[0].nom").value("Centre"));
        mvc.perform(get("/contrats/agences-montant-superieur?montant=10")).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/contrats/echeance?nHeures=24")).andExpect(jsonPath("$.length()").value(1));
        r.setDateFin(jour.plusDays(1));
        mvc.perform(get("/contrats/echeance?nHeures=24")).andExpect(jsonPath("$").isEmpty());
        r.setStatut(StatutReservation.ANNULEE);
        mvc.perform(get(url)).andExpect(jsonPath("$.length()").value(1));
    }
}
