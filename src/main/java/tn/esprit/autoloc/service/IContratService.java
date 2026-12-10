package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.web.dto.AgenceChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;

public interface IContratService {

    ContratResponse create(ContratRequest request);
    ContratResponse findById(Long id);
    List<ContratResponse> findAll();
    ContratResponse update(Long id, ContratRequest request);
    void deleteById(Long id);
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    // Keyword — contrats d'un client par nom + prénom
    List<ContratResponse> findContratsByClientNomPrenom(String nom, String prenom);

    // Keyword — agences ayant un contrat supérieur à un montant donné
    List<AgenceResponse> findAgencesAvecContratSuperieurA(BigDecimal montantMinimum);

    // JPQL — contrats arrivant à échéance sous N heures
    List<ContratResponse> findContratsEcheantSousNHeures(int nHeures);

    // JPQL — chiffre d'affaires par agence
    List<AgenceChiffreAffairesDTO> findChiffreAffairesParAgence();
}
