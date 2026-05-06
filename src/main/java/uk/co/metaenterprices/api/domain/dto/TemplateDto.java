package uk.co.metaenterprices.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonView;
import uk.co.metaenterprices.api.domain.Template;
import uk.co.metaenterprices.api.domain.dto.jsonview.View;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;


public record TemplateDto(
    Long id,
    String name,
    TemplateTypeEnum type,
    String description,
    Long countryId,
    Long languageId,
    String content,
    String notRequiredKeys,
    @JsonView(View.Complete.class)
    String originalContent
    ) {

    public TemplateDto(Template template) {
        this(   template.getId(),
                template.getName(),
                template.getType(),
                template.getDescription(),
                template.getCountryId(),
                template.getLanguageId(),
                template.getContent(),
                template.getNotRequiredKeys(),
                template.getOriginalContent()
        );
    }
}
