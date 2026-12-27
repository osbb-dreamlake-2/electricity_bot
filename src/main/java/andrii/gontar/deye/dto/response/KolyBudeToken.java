package andrii.gontar.deye.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KolyBudeToken {
    @JsonProperty("access_token")
    private String token;
}
