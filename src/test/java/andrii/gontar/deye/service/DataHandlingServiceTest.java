package andrii.gontar.deye.service;

import andrii.gontar.deye.config.DisconnectionConfig;
import andrii.gontar.deye.config.FullConfig;
import andrii.gontar.deye.model.Day;
import andrii.gontar.deye.model.FirebaseContainer;
import andrii.gontar.deye.model.Interval;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;


@ExtendWith(MockitoExtension.class)
class DataHandlingServiceTest {
    private TemplateService templateService;
    private TelegramService telegramService;
    private ScheduleService scheduleService;
    private DeyeService deyeService;
    private FirebaseService firebaseService;
    private FullConfig fullConfig;

    private DataHandlingService service() {
        this.fullConfig = Mockito.mock(FullConfig.class);
        this.templateService = Mockito.mock(TemplateService.class);
        this.telegramService = Mockito.mock(TelegramService.class);
        this.scheduleService = Mockito.mock(ScheduleService.class);
        this.deyeService = Mockito.mock(DeyeService.class);
        this.firebaseService = Mockito.mock(FirebaseService.class);
        return new DataHandlingService(fullConfig, telegramService, templateService,
                scheduleService, firebaseService, deyeService);
    }

    @Test
    public void processDataBothNull() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(0)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(0)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }


    @Test
    public void processDataIntervalsEmpty() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.emptyMap());
        service.processData();
        Mockito.verify(telegramService, Mockito.times(0)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(0)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }


    @Test
    public void processDataIntervalsSingletonEmpty() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Collections.emptyList()));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(0)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(0)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }

    @Test
    public void processDataIntervalsSingletonSingleInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Collections.singletonList(new Interval(1, 0, 3, 30))));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }

    @Test
    public void processDataIntervalsSingletonSingleIntervalSame() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Collections.singletonMap("test-day", Collections.singletonList(new Interval(1, 0, 3, 30))));
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Collections.singletonList(new Interval(1, 0, 3, 30))));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(0)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(0)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(0)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }

    @Test
    public void processDataIntervalsSingletonSingleChangedInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Collections.singletonMap("test-day", Collections.singletonList(new Interval(1, 0, 4, 30))));
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Collections.singletonList(new Interval(1, 0, 3, 30))));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }


    @Test
    public void processDataIntervalsSingletonSingleAddInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Collections.singletonMap("test-day", Collections.singletonList(new Interval(1, 0, 4, 30))));
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Arrays.asList(new Interval(1, 0, 4, 30), new Interval(11, 30, 14, 30))));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }


    @Test
    public void processDataIntervalsSingletonSingleRemoveInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Collections.singletonMap("test-day", Arrays.asList(new Interval(1, 0, 4, 30), new Interval(11, 30, 14, 30))));
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Arrays.asList(new Interval(1, 0, 4, 30))));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }

    @Test
    public void processDataIntervalsSingletonRemoveDayInterval() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Map.of("test-day", Arrays.asList(new Interval(1, 0, 4, 30)), "test-day2", Arrays.asList(new Interval(11, 30, 14, 30))));
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Arrays.asList(new Interval(1, 0, 4, 30))));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(0)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(0)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(0)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }


    @Test
    public void processDataIntervalsSingletonAddDayInterval() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Map.of("test-day", Arrays.asList(new Interval(1, 0, 4, 30))));
        }});
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Map.of(new Day("test-day", 1), Arrays.asList(new Interval(1, 0, 4, 30)), new Day("test-day2", 2), Arrays.asList(new Interval(11, 30, 14, 30))));
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(Mockito.any());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
    }
}