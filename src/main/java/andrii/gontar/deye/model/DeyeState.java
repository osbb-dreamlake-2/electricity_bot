package andrii.gontar.deye.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class DeyeState extends DeyeBasic{
    private Boolean published;
    private Integer socStarted;
    private Integer socEnded;
    private List<Integer> notifications;
    private LocalDateTime started;
    private LocalDateTime finished;
}
