package uk.co.metaenterprices.api.infra.log;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeDesSerializer;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeSerializer;

import java.time.LocalDateTime;

@Table(name = "logs")
@Entity(name = "Log")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Log {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private ModuleEnum module;
    private Long dataId;
    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    private LocalDateTime dateTime;
    private Long userId;
    @Enumerated(EnumType.STRING)
    private LogActionEnum action;
    @Lob
    @Column(name="history",columnDefinition="LONGBLOB")
    private String history;

    public Log(ModuleEnum module, Long dataId, LocalDateTime dateTime, Long userId, LogActionEnum action, String history) {
        this.module = module;
        this.dataId = dataId;
        this.dateTime = dateTime;
        this.userId = userId;
        this.action = action;
        this.history = history;
    }

    public Log(ModuleEnum module, Long dataId, LocalDateTime dateTime, Long userId, LogActionEnum action) {
        this.module = module;
        this.dataId = dataId;
        this.dateTime = dateTime;
        this.userId = userId;
        this.action = action;
    }
}
