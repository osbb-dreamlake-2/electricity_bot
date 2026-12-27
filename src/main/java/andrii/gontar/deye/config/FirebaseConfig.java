package andrii.gontar.deye.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FirebaseConfig {
    private boolean enable;
    private String auth;
    private String db;
}
