package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
@Table(name = "contractOrderCodeSequence")
@Entity(name = "ContractOrderCodeSequence")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ContractOrderCodeSequence implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer year;

    private Integer lastId;
}
