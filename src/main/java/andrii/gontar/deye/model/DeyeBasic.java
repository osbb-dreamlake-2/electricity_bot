package andrii.gontar.deye.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class DeyeBasic {
    private String gridStatus;
    private LocalDateTime timestamp;
    private List<Float> voltage;
    private Float frequency;
}
