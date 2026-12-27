package andrii.gontar.deye.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class InvertorConfig {
    private boolean enable;
    private String email;
    @JsonProperty("password_sha256")
    private String passwordHash;
    @JsonProperty("app_secret")
    private String appSecret;
    @JsonProperty("app_id")
    private String appId;
    private String device;
}
