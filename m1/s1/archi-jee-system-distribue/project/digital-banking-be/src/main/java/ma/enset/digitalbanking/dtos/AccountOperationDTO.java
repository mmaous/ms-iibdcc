package ma.enset.digitalbanking.dtos;

import lombok.Getter;
import lombok.Setter;
import ma.enset.digitalbanking.enums.OperationType;

import java.util.Date;

@Getter @Setter
public class AccountOperationDTO {
  private Long id;
  private Date operationDate;
  private double amount;
  private OperationType type;
  private String description;
}