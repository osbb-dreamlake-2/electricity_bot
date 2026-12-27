package andrii.gontar.deye.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class GridSchedule {
    Map<String, List<Interval>> schedule;
}
