package andrii.gontar.deye.service;

import andrii.gontar.deye.config.FirebaseConfig;
import andrii.gontar.deye.config.InvertorConfig;
import andrii.gontar.deye.dto.request.LoginDto;
import andrii.gontar.deye.dto.response.TokenDto;
import andrii.gontar.deye.model.FirebaseContainer;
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

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FirebaseServiceTest {

    private RestClient restClient;
    private FirebaseConfig config;

    @Test
    void saveState_disableSave() {
        FirebaseService service = service();
        Mockito.when(config.isEnable()).thenReturn(false);
        FirebaseContainer container = new FirebaseContainer();
        FirebaseContainer result = service.saveState(container);
        Assertions.assertTrue(container == result);
        Mockito.verify(restClient, Mockito.times(0)).put();
    }

    @Test
    void saveState_emptyContainer() {
        FirebaseService service = service();
        Mockito.when(config.isEnable()).thenReturn(true);
        Assertions.assertNull(service.saveState(null));
        Mockito.verify(restClient, Mockito.times(0)).put();
    }

    @Test
    void saveState_saveCorrect() {
        FirebaseService service = service();
        Mockito.when(config.isEnable()).thenReturn(true);
        FirebaseContainer container = new FirebaseContainer();
        Mockito.when(restClient.put()
                        .uri(Mockito.any(URI.class))
                        .contentType(Mockito.eq(MediaType.APPLICATION_JSON))
                        .accept(Mockito.eq(MediaType.APPLICATION_JSON))
                        .body(Mockito.eq(container))
                        .retrieve()
                        .onStatus(Mockito.any(), Mockito.any())
                        .toEntity(Mockito.eq(FirebaseContainer.class)))
                .thenReturn(ResponseEntity.ok(container));
        FirebaseContainer result = service.saveState(container);
        Assertions.assertTrue(container == result);
        Mockito.verify(restClient, Mockito.times(2)).put();
    }

    @Test
    void saveState_saveErrorCode() {
        FirebaseService service = service();
        Mockito.when(config.isEnable()).thenReturn(true);
        FirebaseContainer container = new FirebaseContainer();
        Mockito.when(restClient.put()
                        .uri(Mockito.any(URI.class))
                        .contentType(Mockito.eq(MediaType.APPLICATION_JSON))
                        .accept(Mockito.eq(MediaType.APPLICATION_JSON))
                        .body(Mockito.eq(container))
                        .retrieve()
                        .onStatus(Mockito.any(), Mockito.any())
                        .toEntity(Mockito.eq(FirebaseContainer.class)))
                .thenReturn(ResponseEntity.badRequest().build());
        FirebaseContainer result = service.saveState(container);
        Assertions.assertNull(result);
        Mockito.verify(restClient, Mockito.times(2)).put();
    }

    @Test
    void saveState_saveEmptyBody() {
        FirebaseService service = service();
        Mockito.when(config.isEnable()).thenReturn(true);
        FirebaseContainer container = new FirebaseContainer();
        Mockito.when(restClient.put()
                        .uri(Mockito.any(URI.class))
                        .contentType(Mockito.eq(MediaType.APPLICATION_JSON))
                        .accept(Mockito.eq(MediaType.APPLICATION_JSON))
                        .body(Mockito.eq(container))
                        .retrieve()
                        .onStatus(Mockito.any(), Mockito.any())
                        .toEntity(Mockito.eq(FirebaseContainer.class)))
                .thenReturn(ResponseEntity.ok().build());
        FirebaseContainer result = service.saveState(container);
        Assertions.assertNull(result);
        Mockito.verify(restClient, Mockito.times(2)).put();
    }

    private FirebaseService service() {
        this.restClient = Mockito.mock(RestClient.class, Answers.RETURNS_DEEP_STUBS);
        this.config = Mockito.mock(FirebaseConfig.class, Answers.RETURNS_DEEP_STUBS);
        Mockito.reset(restClient, config);
        return new FirebaseService(restClient, config);
    }
}