package andrii.gontar.deye.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class QueueContainer {
    @JsonProperty("2.1")
    private QueueInfo info;
}
