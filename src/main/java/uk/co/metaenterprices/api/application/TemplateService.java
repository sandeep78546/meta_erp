package uk.co.metaenterprices.api.application;

import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Template;
import uk.co.metaenterprices.api.domain.dto.TemplateDto;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.TemplateRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TemplateService {
    private final TemplateRepository templateRepository;

    public TemplateService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public List<Template> findAll() throws Exception{
        return templateRepository.findAll();
    }

    public Template findById (Long templateId) throws Exception {
        return templateRepository.findById(templateId).orElseThrow(() -> new NoSuchElementException("Template with id " + templateId + " not found"));
    }

    public Template findByTypeAndLanguageId (String type, Long languageId) throws Exception {
        TemplateTypeEnum templateType = TemplateTypeEnum.valueOf(type);

        Template t = templateRepository.findByTypeAndLanguageId(templateType, languageId);
        if (t == null) {
            throw new NoSuchElementException("Template with type " + type + " and language id " + languageId + " not found");
        }//if
        return t;
    }

    public void save(Template template) throws Exception {
        templateRepository.save(template);
    }

    public void update(TemplateDto templateDto) throws Exception {
        templateRepository.findById(templateDto.id()).orElseThrow(() -> new NoSuchElementException("Template with id " + templateDto.id() + " not found"));
        Template template = new Template(templateDto);
        templateRepository.save(template);
    }

    public void delete(Long templateId) throws Exception {
        templateRepository.deleteById(templateId);
    }

}
