package andrii.gontar.deye.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@ToString
public class FirebaseContainer {
    private DeyeInfo current;
    private DeyeInfo previous;
    private Map<String, List<Interval>> schedule;
}
