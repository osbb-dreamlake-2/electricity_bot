package andrii.gontar.deye.service;

import andrii.gontar.deye.dto.template.DayInfo;
import andrii.gontar.deye.dto.template.DeyeEvent;
import andrii.gontar.deye.dto.template.IntervalInfo;
import andrii.gontar.deye.model.Day;
import andrii.gontar.deye.model.DeyeInfo;
import andrii.gontar.deye.model.DeyeState;
import andrii.gontar.deye.model.Interval;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class TemplateService {
    TemplateEngine engine;

    public TemplateService() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(true);
        resolver.setCheckExistence(true);
        resolver.setOrder(1);
        engine = new TemplateEngine();
        engine.setTemplateResolver(resolver);
    }

    public String generateInvertorInfo(DeyeState previousStatus, DeyeState newStatus) {
        Context context = new Context();
        DeyeEvent event = new DeyeEvent();
        event.setEventTime(newStatus.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy")));
        event.setPrevType(status(previousStatus.getGridStatus()));
        event.setPrevSoc(previousStatus.getSocStarted());
        event.setNewType(status(newStatus.getGridStatus()));
        event.setNewSoc(previousStatus.getSocEnded());
        event.setFrequency(floatString(newStatus.getFrequency()));
        if (newStatus.getVoltage() != null && newStatus.getVoltage().size() == 3) {
            event.setVoltage1(floatString(newStatus.getVoltage().get(0)));
            event.setVoltage2(floatString(newStatus.getVoltage().get(1)));
            event.setVoltage3(floatString(newStatus.getVoltage().get(2)));
        }
        event.setPrevDuration(durationToString(ChronoUnit.MINUTES.between(previousStatus.getStarted(), previousStatus.getFinished()), ChronoUnit.MINUTES));
        context.setVariable("event", event);
        return engine.process("invertor", context);
    }

    private String floatString(Float floatValue) {
        if(floatValue == null){
            return null;
        }
        return String.format("%.2f", floatValue);
    }

    private String status(String status) {
        if (DeyeConstants.State.GRID.equals(status)) {
            return "STABLE";
        }
        if (DeyeConstants.State.BATTERY.equals(status)) {
            return "OFFLINE";
        }
        if (DeyeConstants.State.GENERATOR.equals(status)) {
            return "UNSTABLE";
        }
        return status;
    }

    public String generateQueueInfo(String queue, Map<Day, List<Interval>> intervals) {
        if (intervals == null || intervals.isEmpty()) {
            return null;
        }
        Context context = new Context();
        context.setLocale(Locale.forLanguageTag("uk_UA"));
        context.setVariable("queue", queue);
        context.setVariable("days", transformData(intervals));
        return engine.process("schedule", context);
    }

    private List<DayInfo> transformData(Map<Day, List<Interval>> intervals) {
        return intervals.keySet().stream().sorted(Comparator.comparingInt(Day::getOrder)).map(k -> {
            String date = k.getDay();
            List<IntervalInfo> intervalInfos = intervals.getOrDefault(k, Collections.emptyList()).stream().map(
                    i -> {
                        String from = i.getFromHour() + ":" + (i.getFromMinute() > 9 ? "" + i.getFromMinute() : "0" + i.getFromMinute());
                        String to = i.getToHour() + ":" + (i.getToMinute() > 9 ? "" + i.getToMinute() : "0" + i.getToMinute());
                        int durationMinutes = (i.getToHour() * 60 + i.getToMinute() - i.getFromHour() * 60 - i.getFromMinute());
                        String duration = durationToString(durationMinutes, ChronoUnit.MINUTES);
                        return new IntervalInfo(from, to, duration);
                    }
            ).toList();
            return new DayInfo(date, intervalInfos);
        }).toList();
    }

    private String durationToString(long duration, ChronoUnit unit) {
        long days = 0;
        long hours = 0;
        long minutes = 0;
        if (ChronoUnit.MINUTES.equals(unit)) {
            minutes = duration % 60;
            hours = duration / 60 % 24;
            days = duration / 60 / 24;
        }
        if (ChronoUnit.SECONDS.equals(unit)) {
            minutes = duration / 60 % 60;
            hours = duration / 60 / 60 % 24;
            days = duration / 60 / 60 / 24;
        }
        return
                (days > 0 ? (days + "дн ") : "") +
                        (hours + "год " + minutes + "хв ");
    }

}
