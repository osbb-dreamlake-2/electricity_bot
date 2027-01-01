package andrii.gontar.deye.service;

import andrii.gontar.deye.config.DisconnectionConfig;
import andrii.gontar.deye.dto.response.GridQueue;
import andrii.gontar.deye.dto.response.KolyBudeToken;
import andrii.gontar.deye.model.Day;
import andrii.gontar.deye.model.Interval;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
public class ScheduleService {
    private static final String HOST = "https://kolybude.com";
    private static final String API_LOGIN = "/api/partners/oauth2/token";
    private static final String API_QUEUE = "/api/partners/v1/schedules/vinnytsia?queue=2.1";
    private final RestClient restClient;
    private final DisconnectionConfig disconnectionConfig;

    public ScheduleService(RestClient client, DisconnectionConfig disconnectionConfig) {
        this.disconnectionConfig = disconnectionConfig;
        this.restClient = client;
    }

    public Map<Day, List<Interval>> getSchedule() {
        if(!disconnectionConfig.isEnable()){
            log.info("Schedule check is disable");
            return Collections.emptyMap();
        }
        String token = login();
        if (token == null) {
            log.info("Login was failed");
            return null;
        }
        GridQueue queue = queueInfo(token);
        if (queue == null || queue.getSchedules() == null || queue.getPublished() == null) {
            log.info("Schedule was not published");
            return null;
        }
        Map<Day, List<Interval>> intervals = new HashMap<>();
        if (Boolean.TRUE.equals(queue.getPublished().getToday())) {
            intervals.put(new Day(queue.getTodayDate(), 0), queue.getSchedules().getInfo().getToday().stream()
                    .map(this::toInterval).filter(Objects::nonNull).toList());
        } else {
            intervals.put(new Day(queue.getTodayDate(), 0), Collections.emptyList());
        }
        if (Boolean.TRUE.equals(queue.getPublished().getTomorrow())) {
            intervals.put(new Day(queue.getTomorrowDate(), 1), queue.getSchedules().getInfo().getTomorrow().stream()
                    .map(this::toInterval).filter(Objects::nonNull).toList());
        }
        log.info("Intervals was processed for days {}", intervals.keySet());
        return intervals;
    }

    private Interval toInterval(List<String> info) {
        if (info.size() != 2) {
            return null;
        }
        String[] from = info.get(0).split(":");
        String[] to = info.get(1).split(":");
        Interval interval = new Interval();
        interval.setFromHour(Integer.valueOf(from[0]));
        interval.setFromMinute(Integer.valueOf(from[1]));
        interval.setToHour(Integer.valueOf(to[0]));
        interval.setToMinute(Integer.valueOf(to[1]));
        return interval;
    }

    private String login() {
        ResponseEntity<KolyBudeToken> tokenResponse = restClient.post()
                .uri(HOST + API_LOGIN)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header("Authorization", "Basic " + Base64.getEncoder()
                        .encodeToString((disconnectionConfig.getClientId()+":"+disconnectionConfig.getClientSecret()).getBytes(StandardCharsets.UTF_8)))
                .body("grant_type=client_credentials")
                .retrieve()
                .onStatus(HttpStatusCode::isError, ((request, response) -> log.warn("Error happened: {} {}", request.getURI(), response.getStatusCode())))
                .toEntity(KolyBudeToken.class);
        if (tokenResponse.getStatusCode().is2xxSuccessful() && tokenResponse.hasBody()) {
            return tokenResponse.getBody().getToken();
        }
        return null;
    }


    private GridQueue queueInfo(String token) {
        ResponseEntity<GridQueue> tokenResponse = restClient.get().uri(HOST + API_QUEUE)
                .header("Authorization", "Bearer " + token)
                .retrieve().toEntity(GridQueue.class);
        if (tokenResponse.getStatusCode().is2xxSuccessful() && tokenResponse.hasBody()) {
            return tokenResponse.getBody();
        }
        return null;
    }
}
