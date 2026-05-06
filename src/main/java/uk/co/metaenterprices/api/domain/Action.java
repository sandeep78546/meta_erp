package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ValidationTypeEnum;


@Table(name = "actions")
@Entity(name = "Action")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Action{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @Enumerated(EnumType.STRING)
    private ValidationTypeEnum validationType;
    
    @Enumerated(EnumType.STRING)
    @Deprecated
    private TemplateTypeEnum templateType;
    
    @ManyToOne
    private Template template;
    
    public TemplateTypeEnum getTemplateType() {
        return (template == null ? templateType : template.getType());
    }

}
