package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.Template;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;

public interface TemplateRepository extends JpaRepository<Template, Long> {

    //TODO: This method won't work if there are many templates with the same type. If more templates
    // will be created with same type, this method must be changed or removed.
//    Template findByType(TemplateTypeEnum type);

    Template findByTypeAndLanguageId(TemplateTypeEnum type, Long languageId);

}
