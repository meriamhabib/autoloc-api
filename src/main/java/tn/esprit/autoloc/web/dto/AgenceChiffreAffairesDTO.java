package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Projection JPQL : chiffre d'affaires (somme des montants de contrats) par agence.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgenceChiffreAffairesDTO {

    private Long idAgence;
    private String nomAgence;
    private BigDecimal chiffreAffaires;
}
