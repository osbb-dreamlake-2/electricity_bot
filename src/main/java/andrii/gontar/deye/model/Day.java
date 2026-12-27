package andrii.gontar.deye.model;

import lombok.*;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Day {
    private String day;
    private int order;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Day day1 = (Day) o;
        return Objects.equals(day, day1.day);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(day);
    }
}
