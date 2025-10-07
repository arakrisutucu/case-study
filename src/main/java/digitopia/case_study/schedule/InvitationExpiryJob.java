package digitopia.case_study.schedule;

import digitopia.case_study.service.InvitationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvitationExpiryJob {

    private final InvitationService invitationService;

    // daily at 03:00
    @Scheduled(cron = "0 0 3 * * *")
    public void run() {
        invitationService.expireOldPending();
    }
}
