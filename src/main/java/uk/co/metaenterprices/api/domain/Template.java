package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.TemplateDto;
import uk.co.metaenterprices.api.domain.dto.jsonview.View;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Table(name = "templates")
@Entity(name = "Template")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Template {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @Enumerated(EnumType.STRING)
    private TemplateTypeEnum type;
    
    private String description;
    
    private Long countryId;

    private Long languageId;
    
    @Lob
    @Column(name="content",columnDefinition="LONGBLOB")
    private String content;

    //String format: [{KEY_1},{KEY_2}]
    @Size(min = 0, max = 2000)
    private String notRequiredKeys;

    @Lob
    @Column(name="originalContent",columnDefinition="LONGBLOB")
    @JsonView(View.Complete.class)
    private String originalContent;

    public Template(TemplateDto dto) {
        this.setId(dto.id());
        this.setName(dto.name());
        this.setType(dto.type());
        this.setDescription(dto.description());
        this.setCountryId(dto.countryId());
        this.setLanguageId(dto.languageId());
        this.setContent(dto.content());
        this.setNotRequiredKeys(dto.notRequiredKeys());
        this.setOriginalContent(dto.originalContent());
    }
    
    public List<String> getNotRequiredKeysAsList() {
        List<String> keyList=  new ArrayList<String>();
        if (!notRequiredKeys.isBlank()) {
            notRequiredKeys = notRequiredKeys.replace("[", "").replace("]", "");
            String[] keys = notRequiredKeys.split("\\.");
            if (keys.length > 0) {
                keyList = Arrays.asList(keys);
            } else {
                keyList.add(notRequiredKeys);
            }//if
        }//if
        
        return keyList;
    }

    @JsonIgnore
    public String getDecodedContent() {
        return base64Decode(this.getContent());
    }
    
    public String base64Decode(String encoded) {
        byte[] decodedBytes = Base64.getDecoder().decode(encoded);
        return new String(decodedBytes);
    }
    
    public boolean isKeyRequired(String key) {
        if (notRequiredKeys == null || notRequiredKeys.isBlank()) {
            return true;
        }//if
        return (!notRequiredKeys.contains(key));
    }
    
    public TemplateTypeEnum getType() {
        return type;
    }

    public List<String> getKeys() {
        List<String> values = new ArrayList<>();

        Pattern pattern = Pattern.compile("\\{([^}]*)\\}|\\[([^]]*)\\]");
        Matcher matcher = pattern.matcher(this.getDecodedContent());

        while (matcher.find()) {
            String value = matcher.group();
            values.add(value);
        }

        return values;
    }    
    
}
