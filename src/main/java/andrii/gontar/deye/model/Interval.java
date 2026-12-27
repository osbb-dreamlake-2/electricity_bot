package andrii.gontar.deye.model;

import lombok.*;

@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class Interval {
    private Integer fromHour;
    private Integer fromMinute;
    private Integer toHour;
    private Integer toMinute;

    @Override
    public String toString() {
        return fromHour+":"+(fromMinute>9?""+fromMinute:"0"+fromMinute)+" - "+toHour+":"+(toMinute>9?""+toMinute:"0"+toMinute);
    }
}
