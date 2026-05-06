package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import uk.co.metaenterprices.api.domain.enumarated.DetachedNoteKindEnum;

import java.util.List;


@Entity
@Getter@Setter
public class DetachedNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "contract_id")
    private Long contractId;

    @Column(name = "generated_file_id")
    private Long generatedFileId;

    @Enumerated(EnumType.STRING)
    private DetachedNoteKindEnum kind;

    @OneToMany(orphanRemoval = true, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "detached_note_id")
    private List<DetachedNoteDetail> details;

    private String complement;

}