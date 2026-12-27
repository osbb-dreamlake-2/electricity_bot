package andrii.gontar.deye.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FullConfig {
    private ReportingConfig reporting;
    private InvertorConfig invertor;
    private DisconnectionConfig disconnection;
    private FirebaseConfig firebase;
}
