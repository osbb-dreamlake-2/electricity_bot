package andrii.gontar.deye.service;

import andrii.gontar.deye.config.InvertorConfig;
import andrii.gontar.deye.dto.request.InvertorRequestDto;
import andrii.gontar.deye.dto.request.LoginDto;
import andrii.gontar.deye.dto.response.InverterContainerDto;
import andrii.gontar.deye.dto.response.InverterDto;
import andrii.gontar.deye.dto.response.KeyValueData;
import andrii.gontar.deye.dto.response.TokenDto;
import andrii.gontar.deye.model.DeyeInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static andrii.gontar.deye.service.DeyeConstants.InvertorState.*;

@Slf4j
public class DeyeService {
    private static final String HOST = "https://eu1-developer.deyecloud.com/";
    private final RestClient restClient;
    private String token;

    private final InvertorConfig invertorConfig;

    public DeyeService(RestClient restClient, InvertorConfig invertorConfig) {
        this.restClient = restClient;
        this.invertorConfig = invertorConfig;
    }

    public DeyeInfo getInfo() {
        if (!invertorConfig.isEnable()) {
            return null;
        }
        if (!login()) {
            log.warn("Deye cloud login was failed");
            return null;
        }
        ResponseEntity<InverterContainerDto> deyeEntity = restClient
                .post()
                .uri(URI.create(HOST.concat(DeyeConstants.Url.DEVICE)))
                .header("Authorization", "Bearer " + this.token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new InvertorRequestDto())
                .retrieve()
                .onStatus(HttpStatusCode::isError, ((request, response) -> log.warn("Error happened: {} {}", request.getURI(), response.getStatusCode())))
                .toEntity(InverterContainerDto.class);
        if (deyeEntity.getStatusCode().is2xxSuccessful() && deyeEntity.hasBody()) {
            InverterContainerDto dto = Objects.requireNonNull(deyeEntity.getBody());
            InverterDto inverterDto = dto.getDeviceDataList().getFirst();
            DeyeInfo info = new DeyeInfo();
            info.setTimestamp(LocalDateTime.ofInstant(Instant.ofEpochMilli(inverterDto.getCollectionTime() * 1000), ZoneId.of("Europe/Kiev")));
            info.setDeviceStatus(switch (inverterDto.getDeviceState()) {
                case 1 -> ONLINE_VALUE;
                case 2 -> ALERT_VALUE;
                default -> OFFLINE_VALUE;
            });
            if (inverterDto.getDeviceState() == 1 && inverterDto.getDataList() != null) {
                String gridStatus = getValue(inverterDto.getDataList(), DeyeConstants.Key.GRID_STATUS);
                String soc = getValue(inverterDto.getDataList(), DeyeConstants.Key.STATE_OF_CHARGE);
                if (DeyeConstants.GridState.ONLINE.equals(gridStatus)) {
                    info.setGridStatus(DeyeConstants.State.GRID);
                } else {
                    String gridVoltageL1 = getValue(inverterDto.getDataList(), DeyeConstants.Key.GRID_VOLTAGE_L1);
                    String gridVoltageL2 = getValue(inverterDto.getDataList(), DeyeConstants.Key.GRID_VOLTAGE_L2);
                    String gridVoltageL3 = getValue(inverterDto.getDataList(), DeyeConstants.Key.GRID_VOLTAGE_L3);
                    String gridFrequency = getValue(inverterDto.getDataList(), DeyeConstants.Key.GRID_FREQUENCY);
                    List<Float> voltage = Arrays.asList(Float.parseFloat(gridVoltageL1), Float.parseFloat(gridVoltageL2), Float.parseFloat(gridVoltageL3));
                    if (voltage.stream().anyMatch(v -> v > 1)) {
                        info.setGridStatus(DeyeConstants.State.GENERATOR);
                        info.setVoltage(voltage);
                        info.setFrequency(Float.parseFloat(gridFrequency));
                    } else {
                        info.setGridStatus(DeyeConstants.State.BATTERY);
                    }
                }
                info.setSoc(Integer.valueOf(soc));
            }
            return info;
        }
        log.warn("Deye cloud returns: status {}", deyeEntity.getStatusCode());
        return null;
    }

    private String getValue(List<KeyValueData> list, String key) {
        return list.stream().filter(v -> key.equals(v.getKey())).map(KeyValueData::getValue).findFirst().orElse(null);
    }

    private boolean login() {
        ResponseEntity<TokenDto> tokenEntity = restClient
                .post()
                .uri(URI.create(HOST.concat(DeyeConstants.Url.LOGIN).concat("?").concat("appId=" + invertorConfig.getAppId())))
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginDto(invertorConfig.getAppSecret(),
                        invertorConfig.getEmail(),
                        invertorConfig.getPasswordHash()))
                .retrieve()
                .onStatus(HttpStatusCode::isError, ((request, response) -> log.warn("Error happened: {} {}", request.getURI(), response.getStatusCode())))
                .toEntity(TokenDto.class);
        if (tokenEntity.getStatusCode().is2xxSuccessful() && tokenEntity.hasBody()) {
            this.token = Objects.requireNonNull(tokenEntity.getBody()).getAccessToken();
            return true;
        }
        return false;
    }


}
