package andrii.gontar.deye.service;

import andrii.gontar.deye.config.ReportingConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
public class TelegramService {
    private final String url;
    private final RestClient restClient;

    private final ReportingConfig reportingConfig;

    public TelegramService(RestClient restClient, ReportingConfig reportingConfig) {
        this.reportingConfig = reportingConfig;
        this.restClient = restClient;
        url = "https://api.telegram.org/bot" + reportingConfig.getSecret() + "/sendRichMessage";
    }

    public boolean sendMessage(String type, String message) {
        return sendMessage(type, reportingConfig.getChat(), message);
    }
    public boolean sendAdminMessage(String type, String message) {
        return sendMessage(type, reportingConfig.getAdminChat(), message.replaceAll("\n", "<br/>"));
    }
    private boolean sendMessage(String type, String chatId,  String message) {
        if (reportingConfig.isLogging()) {
            try {
                Files.write(Paths.get(String.join("_", type, new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date())+".html")),
                        Collections.singleton(message));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (!reportingConfig.isEnable() || !reportingConfig.getTypes().contains(type)) {
            log.info("Telegram message was skipped");
            return false;
        }
        log.info("Send telegram message in channel {} type {}", chatId, type);
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap();
        params.add("chat_id", chatId);
        params.add("rich_message", "{\"html\":\"" + message + "\"}");
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                .queryParams(params);
        URI uri = builder.build().encode().toUri();
        restClient.get().uri(uri).retrieve().toEntity(String.class);
        return true;
    }
}
