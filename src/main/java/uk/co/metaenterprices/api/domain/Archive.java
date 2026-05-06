package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "archive")
@Entity(name = "Archive")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Archive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Lob
    @Column(name="content",columnDefinition="LONGBLOB")
    private String content;


}
