package ma.enset.digitalbanking.dtos;

import lombok.Getter;
import lombok.Setter;
import ma.enset.digitalbanking.enums.AccountStatus;

import java.util.Date;

@Getter
@Setter
public class SavingAccountDTO extends BankAccountDTO {
  private String id;
  private double balance;
  private Date createdAt;
  private AccountStatus status;
  private CustomerDTO customerDTO;
  private double interestRate;
}