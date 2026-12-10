package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.web.dto.AgenceChiffreAffairesDTO;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    Optional<Contrat> findFirstByDateSignature(LocalDate dateSignature);

    // -------------------------------------------------------------------------
    // Keyword query — Contrats d'un client par nom + prénom
    // -------------------------------------------------------------------------
    List<Contrat> findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(
            String nom, String prenom);

    // -------------------------------------------------------------------------
    // Keyword query — Agences ayant un contrat dont le montant > seuil
    // -------------------------------------------------------------------------
    @Query("""
           SELECT DISTINCT v.agence FROM Contrat c
           JOIN c.reservation r
           JOIN r.vehicule v
           WHERE v.agence IS NOT NULL
             AND c.montantTotal > :montantMinimum
           """)
    List<Agence> findAgencesAvecContratSuperieurA(@Param("montantMinimum") BigDecimal montantMinimum);

    // -------------------------------------------------------------------------
    // JPQL — Contrats arrivant à échéance (méthode existante conservée)
    // -------------------------------------------------------------------------
    @Query("""
           SELECT c FROM Contrat c
           JOIN FETCH c.reservation r
           WHERE c.valide = true
             AND r.statut = :statut
             AND r.dateFin BETWEEN :debut AND :fin
           """)
    List<Contrat> findContratsArrivantAEcheance(
            @Param("statut") StatutReservation statut,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin);

    // -------------------------------------------------------------------------
    // JPQL — Contrats arrivant à échéance sous N heures
    // -------------------------------------------------------------------------
    @Query("""
           SELECT c FROM Contrat c
           JOIN FETCH c.reservation r
           WHERE c.valide = true
             AND r.dateFin BETWEEN :maintenant AND :echeance
           """)
    List<Contrat> findContratsEcheantSousNHeures(
            @Param("maintenant") LocalDate maintenant,
            @Param("echeance") LocalDate echeance);

    // -------------------------------------------------------------------------
    // JPQL — Chiffre d'affaires (somme des montants de contrats) par agence
    // -------------------------------------------------------------------------
    @Query("""
           SELECT new tn.esprit.autoloc.web.dto.AgenceChiffreAffairesDTO(
               r.vehicule.agence.idAgence,
               r.vehicule.agence.nom,
               SUM(c.montantTotal)
           )
           FROM Contrat c
           JOIN c.reservation r
           WHERE r.vehicule IS NOT NULL
             AND r.vehicule.agence IS NOT NULL
           GROUP BY r.vehicule.agence.idAgence, r.vehicule.agence.nom
           """)
    List<AgenceChiffreAffairesDTO> findChiffreAffairesParAgence();
}
