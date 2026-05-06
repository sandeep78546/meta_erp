package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.GeneratedFile;

public record GeneratedFileUpdateDto(

        Long id,
        String content
) {
    public GeneratedFileUpdateDto(GeneratedFile generatedFile) {
        this(generatedFile.getId(), generatedFile.getContent());
    }
}
