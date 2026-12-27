package andrii.gontar.deye.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class InverterDto {
    private String deviceSn;
    private Integer deviceState;//1 -online, 2 - alert, 3 -offline
    private Long collectionTime;
    private List<KeyValueData> dataList;
}
