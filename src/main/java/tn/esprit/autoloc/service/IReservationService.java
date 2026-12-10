package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.web.dto.ClientTopReservationsDTO;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

public interface IReservationService {

    ReservationResponse create(ReservationRequest request);
    ReservationResponse findById(Long id);
    List<ReservationResponse> findAll();
    ReservationResponse update(Long id, ReservationRequest request);
    void deleteById(Long id);
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);

    // Keyword — réservations d'un client pour un véhicule, date fin entre deux bornes, triées desc
    List<ReservationResponse> findReservationsByClientVehiculeEtPeriodeDateFin(
            Long idClient, Long idVehicule, LocalDate dateFinDebut, LocalDate dateFinFin);

    // JPQL — véhicules disponibles pour une ville, catégorie et période
    List<VehiculeResponse> findVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);

    // JPQL — top 5 clients par nombre de réservations
    List<ClientTopReservationsDTO> findTop5ClientsParNombreDeReservations();
}
