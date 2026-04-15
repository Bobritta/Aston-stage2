package userservice.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import userservice.service.UserEventService;

@Component
@RequiredArgsConstructor
public class EventScheduler {

    private final UserEventService eventService;

    @Scheduled(cron = "${app.scheduler.event-processing-cron:*/20 * * * * *}")
    public void scheduleEventProcessing() {
        eventService.processPendingEvents();
    }
}
