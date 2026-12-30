package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.domain.StatutReservation;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.AgenceChiffreAffairesDTO;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import tn.esprit.autoloc.web.mapper.ContratMapper;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;

    @Override
    public ContratResponse create(ContratRequest request) {
        validerMontant(request.getMontantTotal());
        Contrat contrat = ContratMapper.toEntity(request);
        return ContratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    public ContratResponse findById(Long id) {
        return contratRepository.findById(id)
                .map(ContratMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    @Override
    public List<ContratResponse> findAll() {
        return contratRepository.findAll().stream()
                .map(ContratMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ContratResponse update(Long id, ContratRequest request) {
        validerMontant(request.getMontantTotal());
        Contrat existant = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
        existant.setDateSignature(request.getDateSignature());
        existant.setMontantTotal(request.getMontantTotal());
        existant.setValide(request.isValide());
        return ContratMapper.toResponse(contratRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de signature, de début et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }

        Contrat contrat = contratRepository.findFirstByDateSignature(dateSignature)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contrat introuvable avec la date de signature " + dateSignature));

        Reservation reservation = reservationRepository.findFirstByDateDebutAndDateFin(dateDebut, dateFin)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réservation introuvable pour la période du " + dateDebut + " au " + dateFin));

        Reservation ancienneReservation = contrat.getReservation();
        if (ancienneReservation != null && !ancienneReservation.equals(reservation)) {
            ancienneReservation.setContrat(null);
        }

        Contrat ancienContrat = reservation.getContrat();
        if (ancienContrat != null && !ancienContrat.equals(contrat)) {
            ancienContrat.setReservation(null);
        }

        reservation.setContrat(contrat);
        contrat.setReservation(reservation);

        reservationRepository.save(reservation);
        return ContratMapper.toDTO(contrat);
    }

    // -------------------------------------------------------------------------
    // Keyword — contrats d'un client par nom + prénom
    // -------------------------------------------------------------------------
    @Override
    public List<ContratResponse> findContratsByClientNomPrenom(String nom, String prenom) {
        return contratRepository
                .findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)
                .stream()
                .map(ContratMapper::toResponse)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Keyword — agences ayant un contrat supérieur à un montant donné
    // -------------------------------------------------------------------------
    @Override
    public List<AgenceResponse> findAgencesAvecContratSuperieurA(BigDecimal montantMinimum) {
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montantMinimum)
                .stream()
                .map(AgenceMapper::toResponse)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // JPQL — contrats arrivant à échéance sous N heures
    // -------------------------------------------------------------------------
    @Override
    public List<ContratResponse> findContratsEcheantSousNHeures(int nHeures) {
        if (nHeures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être positif");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        // La location expire à minuit après la dernière journée réservée.
        LocalDate finExclusive = maintenant.plusHours(nHeures).toLocalDate();
        return contratRepository.findContratsArrivantAEcheance(
                        StatutReservation.CONFIRMEE, maintenant.toLocalDate(), finExclusive)
                .stream()
                .map(ContratMapper::toResponse)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // JPQL — chiffre d'affaires par agence
    // -------------------------------------------------------------------------
    @Override
    public List<AgenceChiffreAffairesDTO> findChiffreAffairesParAgence() {
        return contratRepository.findChiffreAffairesParAgence();
    }

    private void validerMontant(BigDecimal montant) {
        if (montant != null && montant.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le montant total d'un contrat ne peut pas être négatif");
        }
    }
}
