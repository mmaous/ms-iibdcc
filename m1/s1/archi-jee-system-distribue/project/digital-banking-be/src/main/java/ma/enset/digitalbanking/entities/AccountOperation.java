package ma.enset.digitalbanking.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import ma.enset.digitalbanking.enums.OperationType;

import java.util.Date;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AccountOperation {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private Date operationDate;
  private double amount;

  @Enumerated(EnumType.STRING)
  private OperationType type;

  @ManyToOne
  private BankAccount bankAccount;

  private String description;
}