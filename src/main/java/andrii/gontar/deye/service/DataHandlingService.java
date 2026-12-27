package andrii.gontar.deye.service;

import andrii.gontar.deye.config.FullConfig;
import andrii.gontar.deye.model.Day;
import andrii.gontar.deye.model.DeyeInfo;
import andrii.gontar.deye.model.FirebaseContainer;
import andrii.gontar.deye.model.Interval;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static andrii.gontar.deye.service.DeyeConstants.InvertorState.ONLINE_VALUE;

public class DataHandlingService {
    private final RestClient restClient = RestClient.builder().build();
    private final TelegramService telegramService;
    private final TemplateService templateService;
    private final ScheduleService scheduleService;
    private final FirebaseService firebaseService;
    private final DeyeService deyeService;
    private final FullConfig fullConfig;

    //TODO validate config

    public DataHandlingService(FullConfig config) {
        this.fullConfig = config;
        this.telegramService =  new TelegramService(restClient,config.getReporting());
        this.templateService = new TemplateService();
        this.scheduleService = new ScheduleService(restClient, config.getDisconnection());
        this.firebaseService = new FirebaseService(restClient, config.getFirebase());
        this.deyeService = new DeyeService(restClient, config.getInvertor());
    }

    public void processData(){
        DeyeInfo deyeInfo = deyeService.getInfo();
        Map<Day, List<Interval>> intervals = scheduleService.getSchedule();
        updateState(deyeInfo, intervals);
    }

    private FirebaseContainer updateState(DeyeInfo info, Map<Day, List<Interval>> intervals) {
        FirebaseContainer container = firebaseService.getState();
        boolean updatedDeye = updateDeyeStatus(container, info);
        boolean updatedSchedule = updateScheduleStatus(container, intervals);
        if (updatedDeye || updatedSchedule) {
            firebaseService.saveState(container);
        }
        return null;
    }

    private boolean updateScheduleStatus(FirebaseContainer stateContainer, Map<Day, List<Interval>> intervals) {
        if (stateContainer.getSchedule() == null) {
            stateContainer.setSchedule(Collections.emptyMap());
        }
        Map<Day, List<Interval>> missedAndChangedDays = new HashMap<>();
        for (Map.Entry<Day, List<Interval>> entry : intervals.entrySet()) {
            List<Interval> saved = stateContainer.getSchedule().getOrDefault(entry.getKey().getDay(), Collections.emptyList());
            List<Interval> crawled = entry.getValue();
            if (saved.size() != crawled.size() || saved.stream().anyMatch(Predicate.not(crawled::contains))) {
                missedAndChangedDays.put(entry.getKey(), entry.getValue());
            }
        }
        if (missedAndChangedDays.isEmpty()) {
            return false;
        }
        String template = templateService.generateQueueInfo(fullConfig.getDisconnection().getQueue(), missedAndChangedDays);
        if (template != null) {
            telegramService.sendMessage("update_schedule", template);
        }
        stateContainer.setSchedule(intervals.entrySet().stream().collect(Collectors.toMap(v -> v.getKey().getDay(), Map.Entry::getValue)));
        return true;
    }

    private boolean updateDeyeStatus(FirebaseContainer stateContainer, DeyeInfo info) {
        if (info == null || !ONLINE_VALUE.equals(info.getDeviceStatus())) {
            return false;
        }
        if (stateContainer.getCurrent() == null) {
            stateContainer.setCurrent(info);
        } else {
            if (stateContainer.getCurrent().getDeviceStatus().equals(info.getDeviceStatus())) {
                if (stateContainer.getCurrent().getGridStatus().equals(info.getGridStatus())) {
                    return false;
                } else {
                    stateContainer.getCurrent().setFinished(info.getTimestamp());
                    stateContainer.getCurrent().setSocEnded(info.getSoc());
                    stateContainer.setPrevious(stateContainer.getCurrent());
                    info.setStarted(info.getTimestamp());
                    info.setSocStarted(info.getSoc());
                    stateContainer.setCurrent(info);
                }
            } else {
                stateContainer.getCurrent().setFinished(info.getTimestamp());
                stateContainer.getCurrent().setSocEnded(info.getSoc());
                stateContainer.setPrevious(stateContainer.getCurrent());
                info.setStarted(info.getTimestamp());
                info.setSocStarted(info.getSoc());
                stateContainer.setCurrent(info);
            }
        }
        String message = templateService.generateInvertorInfo(stateContainer.getPrevious(), stateContainer.getCurrent());
        telegramService.sendMessage("charge_status", message);
        return true;
    }
}
