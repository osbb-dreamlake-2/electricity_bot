package andrii.gontar.deye.service;

import andrii.gontar.deye.config.FullConfig;
import andrii.gontar.deye.model.*;
import org.springframework.web.client.RestClient;
import tools.jackson.dataformat.toml.TomlMapper;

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
        this.telegramService = new TelegramService(restClient, config.getReporting());
        this.templateService = new TemplateService();
        this.scheduleService = new ScheduleService(restClient, config.getDisconnection());
        this.firebaseService = new FirebaseService(restClient, config.getFirebase());
        this.deyeService = new DeyeService(restClient, config.getInvertor());
    }

    public void processData() {
        DeyeInfo deyeInfo = deyeService.getInfo();
        Map<Day, List<Interval>> intervals = scheduleService.getSchedule();
        updateState(deyeInfo, intervals);
    }

    private FirebaseContainer updateState(DeyeInfo info, Map<Day, List<Interval>> intervals) {
        FirebaseContainer container = firebaseService.getState();
        TomlMapper mapper = new TomlMapper();
        String adminMessages = "Before container: <br/>";
        adminMessages += "<br/>Previous: <br/>" + mapper.writeValueAsString(container.getPrevious());
        adminMessages += "<br/>Current: <br/>" + mapper.writeValueAsString(container.getCurrent());
        adminMessages += "<br/>Schedule: <br/>" + mapper.writeValueAsString(container.getSchedule());
        adminMessages += "<br/><br/>Deye information: " + mapper.writeValueAsString(info);
        adminMessages += "<br/><br/>Intervals: " + mapper.writeValueAsString(intervals);
        boolean updatedDeye = updateDeyeStatus(container, info);
        boolean updatedSchedule = updateScheduleStatus(container, intervals);
        if (updatedDeye || updatedSchedule) {
            adminMessages += "<br/><br/>After container: ";
            adminMessages += "<br/>Previous: <br/>" + mapper.writeValueAsString(container.getPrevious());
            adminMessages += "<br/>Current: <br/>" + mapper.writeValueAsString(container.getCurrent());
            adminMessages += "<br/>Schedule: <br/>" + mapper.writeValueAsString(container.getSchedule());
            adminMessages += "<br/> Update deye: " + updatedDeye;
            adminMessages += "<br/> Update schedule: " + updatedSchedule;
            telegramService.sendAdminMessage("logging", adminMessages);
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
            stateContainer.setCurrent(toState(info));
            return true;
        } else {
            if (stateContainer.getCurrent().getGridStatus().equals(info.getGridStatus())) {
                return false;
            }
            stateContainer.setPrevious(stateContainer.getCurrent());
            stateContainer.getPrevious().setFinished(info.getTimestamp());
            stateContainer.getPrevious().setSocEnded(info.getSoc());
            stateContainer.setCurrent(toState(info));
        }
        String message = templateService.generateInvertorInfo(stateContainer.getPrevious(), stateContainer.getCurrent());
        telegramService.sendMessage("charge_status", message);
        return true;
    }


    private DeyeState toState(DeyeInfo info) {
        DeyeState state = new DeyeState();
        state.setVoltage(info.getVoltage());
        state.setFrequency(info.getFrequency());
        state.setGridStatus(info.getGridStatus());
        state.setTimestamp(info.getTimestamp());
        state.setSocStarted(info.getSoc());
        state.setStarted(info.getTimestamp());
        state.setPublished(true);
        return state;
    }
}
