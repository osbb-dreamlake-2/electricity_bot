package andrii.gontar.deye.service;

import andrii.gontar.deye.config.InvertorConfig;
import andrii.gontar.deye.dto.request.InvertorRequestDto;
import andrii.gontar.deye.dto.request.LoginDto;
import andrii.gontar.deye.dto.response.InverterContainerDto;
import andrii.gontar.deye.dto.response.TokenDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeyeServiceTest {

    private static final Logger log = LoggerFactory.getLogger(DeyeServiceTest.class);
    private RestClient restClient;
    private InvertorConfig config;

    @Test
    void getInfo_disableConfig() {
        DeyeService service = service();
        Mockito.when(config.isEnable()).thenReturn(false);
        assertNull(service.getInfo());
    }

    @Test
    void getInfo_loginBadRequest() {
        DeyeService service = service();
        Mockito.when(config.isEnable()).thenReturn(true);
        Mockito.when(restClient.post()
                .uri(Mockito.any(URI.class))
                .contentType(Mockito.eq(MediaType.APPLICATION_JSON))
                .body(Mockito.any(LoginDto.class))
                .retrieve()
                .onStatus(Mockito.any(), Mockito.any())
                .toEntity(Mockito.eq(TokenDto.class))).thenReturn(ResponseEntity.badRequest().build());
        assertNull(service.getInfo());
    }

    @Test
    void getInfo_loginOkRequestEmptyBody() {
        DeyeService service = service();
        Mockito.when(config.isEnable()).thenReturn(true);
        Mockito.when(restClient.post()
                .uri(Mockito.any(URI.class))
                .contentType(Mockito.eq(MediaType.APPLICATION_JSON))
                .body(Mockito.any(LoginDto.class))
                .retrieve()
                .onStatus(Mockito.any(), Mockito.any())
                .toEntity(Mockito.eq(TokenDto.class))).thenReturn(ResponseEntity.ok().build());
        assertNull(service.getInfo());
    }


    private void login() {
        Mockito.when(config.isEnable()).thenReturn(true);
        Mockito.when(restClient.post()
                .uri(Mockito.any(URI.class))
                .contentType(Mockito.eq(MediaType.APPLICATION_JSON))
                .body(Mockito.any(LoginDto.class))
                .retrieve()
                .onStatus(Mockito.any(), Mockito.any())
                .toEntity(Mockito.eq(TokenDto.class))).thenReturn(ResponseEntity.ok(new TokenDto() {{
            setAccessToken("testToken");
        }}));

    }

    private DeyeService service() {
        this.restClient = Mockito.mock(RestClient.class, Answers.RETURNS_DEEP_STUBS);
        this.config = Mockito.mock(InvertorConfig.class, Answers.RETURNS_DEEP_STUBS);
        return new DeyeService(restClient, config);
    }
}