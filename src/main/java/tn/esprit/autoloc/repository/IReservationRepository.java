package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.web.dto.ClientTopReservationsDTO;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findFirstByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    // -------------------------------------------------------------------------
    // Keyword query — Réservations d'un client pour un véhicule donné,
    // date fin entre deux bornes, triées par date fin décroissant
    // -------------------------------------------------------------------------
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateFinDebut, LocalDate dateFinFin);

    // -------------------------------------------------------------------------
    // JPQL — Véhicules disponibles pour une ville, une catégorie et une période
    //         (exclut les réservations chevauchantes)
    // -------------------------------------------------------------------------
    @Query("""
           SELECT DISTINCT r.vehicule FROM Reservation r
           WHERE r.vehicule.agence.ville = :ville
             AND r.vehicule.categorie = :categorie
             AND r.vehicule.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE
             AND r.vehicule NOT IN (
                 SELECT r2.vehicule FROM Reservation r2
                 WHERE r2.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
                   AND r2.dateDebut < :dateFin
                   AND r2.dateFin > :dateDebut
             )
           """)
    List<tn.esprit.autoloc.domain.Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    // -------------------------------------------------------------------------
    // JPQL — Top 5 clients par nombre de réservations
    // -------------------------------------------------------------------------
    @Query("""
           SELECT new tn.esprit.autoloc.web.dto.ClientTopReservationsDTO(
               r.client.idClient,
               r.client.nom,
               r.client.prenom,
               COUNT(r)
           )
           FROM Reservation r
           WHERE r.client IS NOT NULL
           GROUP BY r.client.idClient, r.client.nom, r.client.prenom
           ORDER BY COUNT(r) DESC
           """)
    List<ClientTopReservationsDTO> findTop5ClientsParNombreDeReservations(
            org.springframework.data.domain.Pageable pageable);
}
