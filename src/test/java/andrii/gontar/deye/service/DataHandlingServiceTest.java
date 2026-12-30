package andrii.gontar.deye.service;

import andrii.gontar.deye.config.DisconnectionConfig;
import andrii.gontar.deye.config.FullConfig;
import andrii.gontar.deye.model.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;


@ExtendWith(MockitoExtension.class)
public class DataHandlingServiceTest {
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
    void processDataBothNull() {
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
    void processDataIntervalsEmpty() {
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
    void processDataIntervalsSingletonEmpty() {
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
    void processDataIntervalsSingletonSingleInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1), Collections.singletonList(new Interval(1, 0, 3, 30))));
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
    }

    @Test
    void processDataIntervalsSingletonSingleIntervalSame() {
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
    void processDataIntervalsSingletonSingleChangedInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Collections.singletonMap("test-day", Collections.singletonList(new Interval(1, 0, 4, 30))));
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1),
                Collections.singletonList(new Interval(1, 0, 3, 30))));
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        Assertions.assertNotNull(container.getSchedule());
        Assertions.assertEquals(1, container.getSchedule().size());
        Assertions.assertTrue(container.getSchedule().containsKey("test-day"));
        Assertions.assertEquals(1, container.getSchedule().get("test-day").size());
        Assertions.assertEquals(1, container.getSchedule().get("test-day").get(0).getFromHour());
        Assertions.assertEquals(0, container.getSchedule().get("test-day").get(0).getFromMinute());
        Assertions.assertEquals(3, container.getSchedule().get("test-day").get(0).getToHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day").get(0).getToMinute());
    }


    @Test
    void processDataIntervalsSingletonSingleAddInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Collections.singletonMap("test-day", Collections.singletonList(new Interval(1, 0, 4, 30))));
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1),
                Arrays.asList(new Interval(1, 0, 4, 30),
                        new Interval(11, 30, 14, 30))));
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        Assertions.assertNotNull(container.getSchedule());
        Assertions.assertEquals(1, container.getSchedule().size());
        Assertions.assertTrue(container.getSchedule().containsKey("test-day"));
        Assertions.assertEquals(2, container.getSchedule().get("test-day").size());
        Assertions.assertEquals(1, container.getSchedule().get("test-day").get(0).getFromHour());
        Assertions.assertEquals(0, container.getSchedule().get("test-day").get(0).getFromMinute());
        Assertions.assertEquals(4, container.getSchedule().get("test-day").get(0).getToHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day").get(0).getToMinute());
        Assertions.assertEquals(11, container.getSchedule().get("test-day").get(1).getFromHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day").get(1).getFromMinute());
        Assertions.assertEquals(14, container.getSchedule().get("test-day").get(1).getToHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day").get(1).getToMinute());
    }


    @Test
    void processDataIntervalsSingletonSingleRemoveInterval() {
        DataHandlingService service = service();
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Collections.singletonMap("test-day", Arrays.asList(new Interval(1, 0, 4, 30), new Interval(11, 30, 14, 30))));
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Collections.singletonMap(new Day("test-day", 1),
                Arrays.asList(new Interval(1, 0, 4, 30))));
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        Assertions.assertNotNull(container.getSchedule());
        Assertions.assertEquals(1, container.getSchedule().size());
        Assertions.assertTrue(container.getSchedule().containsKey("test-day"));
        Assertions.assertEquals(1, container.getSchedule().get("test-day").size());
        Assertions.assertEquals(1, container.getSchedule().get("test-day").get(0).getFromHour());
        Assertions.assertEquals(0, container.getSchedule().get("test-day").get(0).getFromMinute());
        Assertions.assertEquals(4, container.getSchedule().get("test-day").get(0).getToHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day").get(0).getToMinute());
    }

    @Test
    void processDataIntervalsSingletonRemoveDayInterval() {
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
    void processDataIntervalsSingletonAddDayInterval() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setSchedule(Map.of("test-day", Arrays.asList(new Interval(1, 0, 4, 30))));
        }});
        Mockito.when(fullConfig.getDisconnection()).thenReturn(new DisconnectionConfig() {{
            setQueue("1.1");
        }});
        Mockito.when(templateService.generateQueueInfo(Mockito.eq("1.1"), Mockito.anyMap())).thenReturn("data message");
        Mockito.when(deyeService.getInfo()).thenReturn(null);
        Mockito.when(scheduleService.getSchedule()).thenReturn(Map.of(new Day("test-day", 1),
                Arrays.asList(new Interval(1, 0, 4, 30)),
                new Day("test-day2", 2),
                Arrays.asList(new Interval(11, 30, 14, 30))));
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.eq("update_schedule"), Mockito.any());
        Mockito.verify(telegramService, Mockito.times(1)).sendAdminMessage(Mockito.eq("logging"), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());

        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        Assertions.assertNotNull(container.getSchedule());
        Assertions.assertEquals(2, container.getSchedule().size());
        Assertions.assertTrue(container.getSchedule().containsKey("test-day"));
        Assertions.assertEquals(1, container.getSchedule().get("test-day").size());
        Assertions.assertEquals(1, container.getSchedule().get("test-day").get(0).getFromHour());
        Assertions.assertEquals(0, container.getSchedule().get("test-day").get(0).getFromMinute());
        Assertions.assertEquals(4, container.getSchedule().get("test-day").get(0).getToHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day").get(0).getToMinute());
        Assertions.assertTrue(container.getSchedule().containsKey("test-day2"));
        Assertions.assertEquals(1, container.getSchedule().get("test-day2").size());
        Assertions.assertEquals(11, container.getSchedule().get("test-day2").get(0).getFromHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day2").get(0).getFromMinute());
        Assertions.assertEquals(14, container.getSchedule().get("test-day2").get(0).getToHour());
        Assertions.assertEquals(30, container.getSchedule().get("test-day2").get(0).getToMinute());
    }


    @Test
    void processDataAlertInvertor() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ALERT_VALUE);
        }});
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
    void processDataOfflineInvertor() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.OFFLINE_VALUE);
        }});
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
    void processDataOnlineEmptyCurrentInvertor() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer());
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.GRID);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));
            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(0)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        DeyeState current = container.getCurrent();
        Assertions.assertEquals(DeyeConstants.State.GRID, current.getGridStatus());
        Assertions.assertEquals(99, current.getSocStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getTimestamp());
        Assertions.assertNull(current.getFinished());
        Assertions.assertNull(current.getSocEnded());
        Assertions.assertNull(current.getFrequency());
        Assertions.assertNull(current.getVoltage());
        DeyeState previous = container.getPrevious();
        Assertions.assertNull(previous);
    }


    @Test
    void processDataOnlineCurrentSameGrid() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.GRID);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.GRID);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));

            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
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
    void processDataOnlineCurrentSameBattery() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.BATTERY);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.BATTERY);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));

            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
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
    void processDataOnlineCurrentSameGenerator() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.GENERATOR);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.GENERATOR);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));

            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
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
    void processDataOnlineCurrentGeneratorNewBattery() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.GENERATOR);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.BATTERY);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));
            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        DeyeState current = container.getCurrent();
        Assertions.assertEquals(DeyeConstants.State.BATTERY, current.getGridStatus());
        Assertions.assertEquals(99, current.getSocStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getTimestamp());
        Assertions.assertNull(current.getFinished());
        Assertions.assertNull(current.getSocEnded());
        Assertions.assertNull(current.getFrequency());
        Assertions.assertNull(current.getVoltage());
        DeyeState previous = container.getPrevious();
        Assertions.assertEquals(DeyeConstants.State.GENERATOR, previous.getGridStatus());
        Assertions.assertEquals(90, previous.getSocStarted());
        Assertions.assertEquals(99, previous.getSocEnded());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 10), previous.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 15), previous.getTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), previous.getFinished());

    }

    @Test
    void processDataOnlineCurrentGeneratorNewGrid() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.GENERATOR);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.GRID);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));

            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        DeyeState current = container.getCurrent();
        Assertions.assertEquals(DeyeConstants.State.GRID, current.getGridStatus());
        Assertions.assertEquals(99, current.getSocStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getTimestamp());
        Assertions.assertNull(current.getFinished());
        Assertions.assertNull(current.getSocEnded());
        Assertions.assertNull(current.getFrequency());
        Assertions.assertNull(current.getVoltage());

        DeyeState previous = container.getPrevious();
        Assertions.assertEquals(DeyeConstants.State.GENERATOR, previous.getGridStatus());
        Assertions.assertEquals(90, previous.getSocStarted());
        Assertions.assertEquals(99, previous.getSocEnded());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 10), previous.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 15), previous.getTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), previous.getFinished());

    }


    @Test
    void processDataOnlineCurrentBatteryNewGenerator() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.BATTERY);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.GENERATOR);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));

            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        DeyeState current = container.getCurrent();
        Assertions.assertEquals(DeyeConstants.State.GENERATOR, current.getGridStatus());
        Assertions.assertEquals(99, current.getSocStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getTimestamp());
        Assertions.assertNull(current.getFinished());
        Assertions.assertNull(current.getSocEnded());
        Assertions.assertEquals(50F, current.getFrequency());
        Assertions.assertNotNull(current.getVoltage());
        Assertions.assertEquals(3, current.getVoltage().size());
        Assertions.assertEquals(230, current.getVoltage().get(0));
        Assertions.assertEquals(231, current.getVoltage().get(1));
        Assertions.assertEquals(232, current.getVoltage().get(2));
        DeyeState previous = container.getPrevious();
        Assertions.assertEquals(DeyeConstants.State.BATTERY, previous.getGridStatus());
        Assertions.assertEquals(90, previous.getSocStarted());
        Assertions.assertEquals(99, previous.getSocEnded());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 10), previous.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 15), previous.getTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), previous.getFinished());
    }

    @Test
    void processDataOnlineEmptyCurrentBatteryNewGrid() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.BATTERY);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.GRID);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));
            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        DeyeState current = container.getCurrent();
        Assertions.assertEquals(DeyeConstants.State.GRID, current.getGridStatus());
        Assertions.assertEquals(99, current.getSocStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getTimestamp());
        Assertions.assertNull(current.getFinished());
        Assertions.assertNull(current.getSocEnded());
        Assertions.assertNull(current.getFrequency());
        Assertions.assertNull(current.getVoltage());
        DeyeState previous = container.getPrevious();
        Assertions.assertEquals(DeyeConstants.State.BATTERY, previous.getGridStatus());
        Assertions.assertEquals(90, previous.getSocStarted());
        Assertions.assertEquals(99, previous.getSocEnded());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 10), previous.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 15), previous.getTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), previous.getFinished());
    }


    @Test
    void processDataOnlineEmptyCurrentGridNewGenerator() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.GRID);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.GENERATOR);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));
            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        service.processData();
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        DeyeState current = container.getCurrent();
        Assertions.assertEquals(DeyeConstants.State.GENERATOR, current.getGridStatus());
        Assertions.assertEquals(99, current.getSocStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getTimestamp());
        Assertions.assertNull(current.getFinished());
        Assertions.assertNull(current.getSocEnded());
        Assertions.assertEquals(50F, current.getFrequency());
        Assertions.assertNotNull(current.getVoltage());
        Assertions.assertEquals(3, current.getVoltage().size());
        Assertions.assertEquals(230, current.getVoltage().get(0));
        Assertions.assertEquals(231, current.getVoltage().get(1));
        Assertions.assertEquals(232, current.getVoltage().get(2));
        DeyeState previous = container.getPrevious();
        Assertions.assertEquals(DeyeConstants.State.GRID, previous.getGridStatus());
        Assertions.assertEquals(90, previous.getSocStarted());
        Assertions.assertEquals(99, previous.getSocEnded());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 10), previous.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 15), previous.getTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), previous.getFinished());
    }

    @Test
    void processDataOnlineEmptyCurrentGridNewBattery() {
        DataHandlingService service = service();
        Mockito.when(firebaseService.getState()).thenReturn(new FirebaseContainer() {{
            setCurrent(new DeyeState() {{
                setPublished(true);
                setStarted(LocalDateTime.of(2026, 11, 5, 11, 10));
                setTimestamp(LocalDateTime.of(2026, 11, 5, 11, 15));
                setSocStarted(90);
                setGridStatus(DeyeConstants.State.GRID);
            }});
        }});
        Mockito.when(deyeService.getInfo()).thenReturn(new DeyeInfo() {{
            setDeviceStatus(DeyeConstants.InvertorState.ONLINE_VALUE);
            setSoc(99);
            setGridStatus(DeyeConstants.State.BATTERY);
            setTimestamp(LocalDateTime.of(2026, 11, 6, 11, 15));
            setFrequency(50f);
            setVoltage(List.of(230f, 231f, 232f));
        }});
        Mockito.when(scheduleService.getSchedule()).thenReturn(null);
        service.processData();
        ArgumentCaptor<FirebaseContainer> containerArgumentCaptor = ArgumentCaptor.forClass(FirebaseContainer.class);
        Mockito.verify(telegramService, Mockito.times(1)).sendMessage(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(0)).generateQueueInfo(Mockito.any(), Mockito.any());
        Mockito.verify(templateService, Mockito.times(1)).generateInvertorInfo(Mockito.any(), Mockito.any());
        Mockito.verify(firebaseService, Mockito.times(1)).saveState(containerArgumentCaptor.capture());
        Mockito.verify(deyeService, Mockito.times(1)).getInfo();
        Mockito.verify(scheduleService, Mockito.times(1)).getSchedule();
        FirebaseContainer container = containerArgumentCaptor.getValue();
        DeyeState current = container.getCurrent();
        Assertions.assertEquals(DeyeConstants.State.BATTERY, current.getGridStatus());
        Assertions.assertEquals(99, current.getSocStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), current.getTimestamp());
        Assertions.assertNull(current.getFinished());
        Assertions.assertNull(current.getSocEnded());
        Assertions.assertNull(current.getFrequency());
        Assertions.assertNull(current.getVoltage());
        DeyeState previous = container.getPrevious();
        Assertions.assertEquals(DeyeConstants.State.GRID, previous.getGridStatus());
        Assertions.assertEquals(90, previous.getSocStarted());
        Assertions.assertEquals(99, previous.getSocEnded());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 10), previous.getStarted());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 5, 11, 15), previous.getTimestamp());
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 6, 11, 15), previous.getFinished());
    }
}