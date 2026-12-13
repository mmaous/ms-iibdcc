package ma.enset.ap01.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Compte {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private double solde;

  private Date dateCreation;

  @Enumerated(EnumType.STRING)
  private TypeCompte type;
}
