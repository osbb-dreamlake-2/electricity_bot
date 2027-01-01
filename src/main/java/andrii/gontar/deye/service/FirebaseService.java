package andrii.gontar.deye.service;

import andrii.gontar.deye.config.FirebaseConfig;
import andrii.gontar.deye.model.FirebaseContainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.net.URI;

@Slf4j
public class FirebaseService {
    private final RestClient client;
    private final FirebaseConfig config;

    public final String auth;
    public final String host;

    public FirebaseService(RestClient client, FirebaseConfig config) {
        this.client = client;
        this.config = config;

        this.auth = config.getAuth();
        this.host = "https://" + config.getDb() + ".europe-west1.firebasedatabase.app/deyeStatus/current.json";
    }

    public FirebaseContainer getState() {
        log.info("Read firebase data");
        ResponseEntity<FirebaseContainer> info = client
                .get()
                .uri(URI.create(host + "?auth=" + auth))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::isError, ((request, response) -> log.warn("Error happened: {} {}", request.getURI(), response.getStatusCode())))
                .toEntity(FirebaseContainer.class);
        if (!info.getStatusCode().is2xxSuccessful()) {
            log.warn("State was null");
            return null;
        }
        if (!info.hasBody()) {
            FirebaseContainer container = new FirebaseContainer();
            return saveState(container);
        } else {
            return info.getBody();
        }
    }

    public FirebaseContainer saveState(FirebaseContainer container) {
        log.info("Save firebase data");
        if (!config.isEnable()) {
            return container;
        }
        if (container == null) {
            return null;
        }
        ResponseEntity<FirebaseContainer> info = client.put()
                .uri(URI.create(host + "?auth=" + auth))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(container).retrieve()
                .onStatus(HttpStatusCode::isError, ((request, response) -> log.warn("Error happened: {} {}", request.getURI(), response.getStatusCode())))
                .toEntity(FirebaseContainer.class);
        if (info.getStatusCode().is2xxSuccessful() && info.hasBody()) {
            return info.getBody();
        } else {
            log.warn("Saving firebase data was failed");
            return null;
        }
    }
}
