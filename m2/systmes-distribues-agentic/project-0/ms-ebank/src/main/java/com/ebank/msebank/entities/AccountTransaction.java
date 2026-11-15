package com.ebank.msebank.entities;

import com.ebank.msebank.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime timestamp;
    private double amount;
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @ManyToOne
    private Account account;
}
