package andrii.gontar.deye.service;

import andrii.gontar.deye.config.DisconnectionConfig;
import andrii.gontar.deye.config.FirebaseConfig;
import andrii.gontar.deye.dto.response.KolyBudeToken;
import andrii.gontar.deye.model.Day;
import andrii.gontar.deye.model.FirebaseContainer;
import andrii.gontar.deye.model.Interval;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {
    private RestClient restClient;
    private DisconnectionConfig config;
    @Test
    void getSchedule_disabled() {
        ScheduleService service = service();
        Mockito.when(config.isEnable()).thenReturn(false);
        Assertions.assertTrue(service.getSchedule().isEmpty());
    }


    private ScheduleService service() {
        this.restClient = Mockito.mock(RestClient.class, Answers.RETURNS_DEEP_STUBS);
        this.config = Mockito.mock(DisconnectionConfig.class, Answers.RETURNS_DEEP_STUBS);
        Mockito.reset(restClient, config);
        return new ScheduleService(restClient, config);
    }
}