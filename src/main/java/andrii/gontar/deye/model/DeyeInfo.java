package andrii.gontar.deye.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class DeyeInfo {
    private Boolean published;
    private String deviceStatus;
    private Integer soc;
    private Integer socStarted;
    private Integer socEnded;
    private LocalDateTime timestamp;
    private LocalDateTime started;
    private LocalDateTime finished;
    private String gridStatus;
    private List<Float> voltage;
    private Float frequency;
    private List<Integer> notifications;
    private Boolean reported;
}
