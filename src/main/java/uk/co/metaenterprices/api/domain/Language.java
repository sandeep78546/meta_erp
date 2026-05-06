package uk.co.metaenterprices.api.domain;


import jakarta.persistence.*;
import lombok.*;

@Table(name = "languages")
@Entity(name = "Language")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String code;
    private boolean active;
}
