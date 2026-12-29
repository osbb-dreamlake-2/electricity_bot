package andrii.gontar.deye.service;

import andrii.gontar.deye.config.FullConfig;
import andrii.gontar.deye.model.Day;
import andrii.gontar.deye.model.FirebaseContainer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DataHandlingServiceTest {
    private TemplateService templateService;
    private TelegramService telegramService;
    private ScheduleService scheduleService;
    private DeyeService deyeService;
    private FirebaseService firebaseService;

    private DataHandlingService service(){
        FullConfig fullConfig = Mockito.mock(FullConfig.class);
        this.templateService = Mockito.mock(TemplateService.class);
        this.telegramService = Mockito.mock(TelegramService.class);
        this.scheduleService = Mockito.mock(ScheduleService.class);
        this.deyeService = Mockito.mock(DeyeService.class);
        this.firebaseService = Mockito.mock(FirebaseService.class);
        return new DataHandlingService(fullConfig, telegramService, templateService,
                scheduleService, firebaseService, deyeService);
    }

    @Test
    public void processDataBothNull(){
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
    public void processDataIntervalsEmpty(){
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
    public void processDataIntervalsSingleton(){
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
}