package andrii.gontar.deye.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class InverterContainerDto {
    private List<InverterDto> deviceDataList;
}
