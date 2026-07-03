package ma.enset.digitalbanking.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import ma.enset.digitalbanking.enums.AccountStatus;

import java.util.Date;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "TYPE", length = 4)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public abstract class BankAccount {
  @Id
  private String id;
  private double balance;
  private Date createdAt;

  @Enumerated(EnumType.STRING)
  private AccountStatus status;

  @ManyToOne
  private Customer customer;

  @OneToMany(mappedBy = "bankAccount")
  private List<AccountOperation> accountOperations;
}