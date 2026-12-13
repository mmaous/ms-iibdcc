package ma.enset.ap01.dto;

import lombok.*;
import ma.enset.ap01.entities.TypeCompte;
import java.util.Date;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CompteResponseDTO {
    private Long id;
    private Double solde;
    private Date dateCreation;
    private TypeCompte type;
}