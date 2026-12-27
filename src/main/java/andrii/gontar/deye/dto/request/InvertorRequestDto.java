package andrii.gontar.deye.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collections;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvertorRequestDto {
    private String deviceType="INVERTER";
    private List<String> deviceList= Collections.singletonList("2603152811");
}
