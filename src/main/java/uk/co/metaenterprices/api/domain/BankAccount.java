package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "bankaccounts")
@Entity(name = "BankAccount")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String sortCode;
    private String accountNumber;
    private String iban;
    private String swift;
    private String description;

}
