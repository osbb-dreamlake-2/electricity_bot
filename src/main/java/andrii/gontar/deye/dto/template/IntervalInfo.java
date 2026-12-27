package andrii.gontar.deye.dto.template;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class IntervalInfo {
    private String from;
    private String to;
    private String duration;
}
