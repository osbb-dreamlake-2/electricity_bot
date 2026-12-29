package andrii.gontar.deye.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class DeyeInfo extends DeyeBasic{
    private String deviceStatus;
    private Integer soc;
}
