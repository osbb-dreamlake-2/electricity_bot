package andrii.gontar.deye.dto.template;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class DayInfo {
    private String date;
    private List<IntervalInfo> intervals;
}
