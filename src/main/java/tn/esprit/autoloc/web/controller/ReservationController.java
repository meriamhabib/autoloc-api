package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ClientTopReservationsDTO;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

@Tag(name = "Réservations", description = "Gestion des réservations de véhicules")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Lister toutes les réservations")
    @ApiResponse(responseCode = "200", description = "Liste des réservations récupérée avec succès")
    @GetMapping
    public List<ReservationResponse> findAll() {
        return reservationService.findAll();
    }

    @Operation(summary = "Consulter une réservation par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @GetMapping("/{id}")
    public ReservationResponse findById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        return reservationService.findById(id);
    }

    @Operation(summary = "Créer une nouvelle réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou contraintes non respectées")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return reservationService.create(request);
    }

    @Operation(summary = "Modifier une réservation existante")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation modifiée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données de modification invalides"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @PutMapping("/{id}")
    public ReservationResponse update(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request) {
        return reservationService.update(id, request);
    }

    @Operation(summary = "Supprimer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réservation supprimée avec succès"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        reservationService.deleteById(id);
    }

    @Operation(summary = "Affecter une réservation à un client par nom et prénom")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation affectée au client avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides"),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable")
    })
    @PutMapping("/{idReservation}/affecter-client")
    public ReservationResponseDTO affecterReservationAClient(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long idReservation,
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Créer une réservation et son contrat associé en une seule opération")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou client introuvable")
    })
    @PostMapping("/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }

    // =========================================================================
    // Keyword queries
    // =========================================================================

    @Operation(summary = "[Keyword] Réservations d'un client pour un véhicule sur une période de date fin",
               description = "Retourne les réservations d'un client donné pour un véhicule donné, "
                       + "dont la date de fin est comprise entre dateFinDebut et dateFinFin, "
                       + "triées par date de fin décroissante.")
    @ApiResponse(responseCode = "200", description = "Liste des réservations filtrées")
    @GetMapping("/client-vehicule")
    public List<ReservationResponse> findReservationsByClientVehiculeEtPeriodeDateFin(
            @Parameter(description = "Identifiant du client") @RequestParam Long idClient,
            @Parameter(description = "Identifiant du véhicule") @RequestParam Long idVehicule,
            @Parameter(description = "Borne inférieure de date fin (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFinDebut,
            @Parameter(description = "Borne supérieure de date fin (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFinFin) {
        return reservationService.findReservationsByClientVehiculeEtPeriodeDateFin(
                idClient, idVehicule, dateFinDebut, dateFinFin);
    }

    // =========================================================================
    // JPQL queries
    // =========================================================================

    @Operation(summary = "[JPQL] Véhicules disponibles pour une ville, une catégorie et une période",
               description = "Retourne les véhicules dont le statut est DISPONIBLE, rattachés à une agence "
                       + "dans la ville donnée et appartenant à la catégorie demandée, "
                       + "en excluant ceux ayant une réservation chevauchant la période.")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles")
    @GetMapping("/vehicules-disponibles")
    public List<VehiculeResponse> findVehiculesDisponibles(
            @Parameter(description = "Ville de l'agence") @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule (CITADINE, BERLINE, SUV, UTILITAIRE)")
            @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Date de début de la période souhaitée (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la période souhaitée (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return reservationService.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }

    @Operation(summary = "[JPQL] Top 5 des clients par nombre de réservations",
               description = "Retourne les 5 clients ayant effectué le plus grand nombre de réservations.")
    @ApiResponse(responseCode = "200", description = "Top 5 clients")
    @GetMapping("/top5-clients")
    public List<ClientTopReservationsDTO> findTop5ClientsParNombreDeReservations() {
        return reservationService.findTop5ClientsParNombreDeReservations();
    }
}
