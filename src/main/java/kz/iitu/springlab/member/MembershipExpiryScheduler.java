package kz.iitu.springlab.member;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
@EnableScheduling
public class MembershipExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(MembershipExpiryScheduler.class);
    private static final ZoneId ZONE = ZoneId.of("Asia/Almaty");

    @Scheduled(cron = "0 30 1 * * *", zone = "Asia/Almaty")
    public void expireMemberships() {
        LocalDateTime now = LocalDateTime.now(ZONE);
        log.info("Running membership expiry job at {} on thread {}",
                now, Thread.currentThread().getName());
    }
}
