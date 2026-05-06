package uk.co.metaenterprices.api.domain;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FileResponseMessage {
    private String message;

    public FileResponseMessage(String message) {
        this.message = message;
    }

}
