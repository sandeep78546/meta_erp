package uk.co.metaenterprices.api.infra.converter;

import org.springframework.core.convert.converter.Converter;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;

public class StringToEnumConverter implements Converter<String, ModuleEnum> {
    @Override
    public ModuleEnum convert(String source) {

        try {
            return ModuleEnum.valueOf(source.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
