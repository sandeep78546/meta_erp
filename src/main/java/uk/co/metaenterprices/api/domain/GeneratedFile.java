package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.GeneratedFileCreateDto;
import uk.co.metaenterprices.api.domain.dto.GeneratedFileUpdateDto;

@Table(name = "generatedfiles")
@Entity(name = "GeneratedFile")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class GeneratedFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @JsonBackReference
    @JoinColumn(name = "contract_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Contract contract;

    @JsonBackReference(value="offer-generated-file")
    @JoinColumn(name = "offer_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Offer offer;

    private Long templateId;
    
    @Lob
    @Column(name="content",columnDefinition="LONGBLOB")
    private String content;
    
    private Boolean active;
    
    /**
     * Uma vez que podem haver mais de um documento por TYPE, se torna
     * necessário ter o ID de cada documento do tipo em questão.
     * Isso foi feito porque passou a ser possível term N documentos
     * do tiṕo @PackingList para o mesmo @Contract
     */
    private Long generatedTypeId;

    private Long packingListId;

    public GeneratedFile(GeneratedFileCreateDto data) {
        this.name = data.name();
        this.contract = data.contract();
        this.templateId = data.templateId();
        this.content = data.content();
        this.active = true;
    }

    public void updateInfo(GeneratedFileUpdateDto data) {
        if (data.content() != null) {
            this.content = data.content();
        }
    }

}
