package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.AgenceChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;

@Tag(name = "Contrats", description = "Gestion des contrats de location")
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Lister tous les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès")
    @GetMapping
    public List<ContratResponse> findAll() {
        return contratService.findAll();
    }

    @Operation(summary = "Consulter un contrat par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat trouvé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @GetMapping("/{id}")
    public ContratResponse findById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Créer un nouveau contrat (avec paiements éventuels en cascade)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou contraintes non respectées")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponse create(@Valid @RequestBody ContratRequest request) {
        return contratService.create(request);
    }

    @Operation(summary = "Modifier un contrat existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Données de modification invalides"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @PutMapping("/{id}")
    public ContratResponse update(
            @Parameter(description = "Identifiant du contrat") @PathVariable Long id,
            @Valid @RequestBody ContratRequest request) {
        return contratService.update(id, request);
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contrat supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        contratService.deleteById(id);
    }

    @Operation(summary = "Affecter un contrat à une réservation selon la date de signature et la période")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat affecté à la réservation avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres de dates invalides"),
            @ApiResponse(responseCode = "404", description = "Contrat ou réservation introuvable")
    })
    @PutMapping("/affecter-reservation")
    public ContratDTO affecterContratAReservation(
            @Parameter(description = "Date de signature du contrat (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @Parameter(description = "Date de début de la réservation (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la réservation (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    // =========================================================================
    // Keyword queries
    // =========================================================================

    @Operation(summary = "[Keyword] Contrats d'un client par nom et prénom",
               description = "Retourne tous les contrats associés à une réservation du client identifié par son nom et son prénom.")
    @ApiResponse(responseCode = "200", description = "Liste des contrats du client")
    @GetMapping("/client")
    public List<ContratResponse> findContratsByClient(
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return contratService.findContratsByClientNomPrenom(nom, prenom);
    }

    @Operation(summary = "[Keyword] Agences ayant un contrat supérieur à un montant donné",
               description = "Retourne la liste des agences dont au moins un contrat de location dépasse le montant indiqué.")
    @ApiResponse(responseCode = "200", description = "Liste des agences concernées")
    @GetMapping("/agences-montant-superieur")
    public List<AgenceResponse> findAgencesAvecContratSuperieurA(
            @Parameter(description = "Montant minimum (exclus)") @RequestParam BigDecimal montant) {
        return contratService.findAgencesAvecContratSuperieurA(montant);
    }

    // =========================================================================
    // JPQL queries
    // =========================================================================

    @Operation(summary = "[JPQL] Contrats arrivant à échéance sous N heures",
               description = "Contrats valides et confirmés expirant sous N heures. L'expiration a lieu à minuit après la date de fin.")
    @ApiResponse(responseCode = "200", description = "Liste des contrats proches de l'échéance")
    @GetMapping("/echeance")
    public List<ContratResponse> findContratsEcheantSousNHeures(
            @Parameter(description = "Nombre d'heures avant échéance") @RequestParam int nHeures) {
        return contratService.findContratsEcheantSousNHeures(nHeures);
    }

    @Operation(summary = "[JPQL] Chiffre d'affaires par agence",
               description = "Retourne la somme des montants de contrats regroupée par agence.")
    @ApiResponse(responseCode = "200", description = "Chiffre d'affaires par agence")
    @GetMapping("/chiffre-affaires-par-agence")
    public List<AgenceChiffreAffairesDTO> findChiffreAffairesParAgence() {
        return contratService.findChiffreAffairesParAgence();
    }
}
