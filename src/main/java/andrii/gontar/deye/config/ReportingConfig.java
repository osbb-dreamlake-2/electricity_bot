package andrii.gontar.deye.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class ReportingConfig {
    private boolean logging;
    private boolean enable;
    @JsonProperty("telegram_secret")
    private String secret;
    @JsonProperty("telegram_chat")
    private String chat;
    @JsonProperty("telegram_admin_chat")
    private String adminChat;
    @JsonProperty("generator_reporting")
    private Integer generatorReportMin;
    private List<String> types;
    @JsonProperty("battery_low")
    private List<Integer> reportingData;
}
