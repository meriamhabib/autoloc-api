package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Projection JPQL : top clients par nombre de réservations.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientTopReservationsDTO {

    private Long idClient;
    private String nom;
    private String prenom;
    private Long nombreReservations;
}
