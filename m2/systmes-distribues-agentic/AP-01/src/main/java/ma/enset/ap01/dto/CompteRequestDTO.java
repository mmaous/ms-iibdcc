package ma.enset.ap01.dto;

import lombok.*;
import ma.enset.ap01.entities.TypeCompte;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CompteRequestDTO {
    private Double solde;
    private TypeCompte type;
}