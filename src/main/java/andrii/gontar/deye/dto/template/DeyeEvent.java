package andrii.gontar.deye.dto.template;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeyeEvent {
    private String eventTime;
    private String newType;
    private String prevType;
    private String prevDuration;
    private Integer prevSoc;
    private Integer newSoc;
    private String voltage1;
    private String voltage2;
    private String voltage3;
    private String frequency;
}
