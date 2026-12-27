package andrii.gontar.deye.dto.response;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class GridQueue {
    private String todayDate;
    private String tomorrowDate;
    private QueueAvailability published;
    private QueueContainer schedules;
}
