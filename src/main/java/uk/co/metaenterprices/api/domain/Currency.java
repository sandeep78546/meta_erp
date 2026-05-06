package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uk.co.metaenterprices.api.domain.dto.CurrencyCreateDto;

import java.io.Serializable;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter@Setter
public class Currency implements Serializable{
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @NotBlank
    private String description;
    
    @Column(columnDefinition = "boolean default true")    
    private Boolean active;

    @NotNull
    @NotBlank
    private String name;

    @NotNull
    @NotBlank
    private String symbol;

    private String encodeHtmlSymbol;


    public Currency(CurrencyCreateDto data) {
        this.description = data.description();
        this.active = true;
        this.name = data.name();
        this.symbol = data.symbol();
        this.encodeHtmlSymbol = data.encodeHtmlSymbol();
    }

    public void updateInfo(CurrencyCreateDto data) {
        if (data.description()!= null) {
            this.description = data.description();
        }
        if (this.active!= data.active()) {
            this.active = data.active();
        }
        this.name = data.name();
        this.symbol = data.symbol();
        this.encodeHtmlSymbol = data.encodeHtmlSymbol();
    }
    
}
