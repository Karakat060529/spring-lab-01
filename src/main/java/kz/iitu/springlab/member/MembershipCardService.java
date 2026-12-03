package kz.iitu.springlab.member;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Service
public class MembershipCardService {

    private static final Logger log = LoggerFactory.getLogger(MembershipCardService.class);

    @Async
    public CompletableFuture<Void> renderCard(long memberId) {
        log.info("Rendering membership card for member {} on thread {}",
                memberId, Thread.currentThread().getName());
        try {
            Thread.sleep(Duration.ofSeconds(2));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Finished rendering membership card for member {} on thread {}",
                memberId, Thread.currentThread().getName());
        return CompletableFuture.completedFuture(null);
    }

    public void renderCardSelfInvocation(long memberId) {
        log.info("Self-invocation trigger for member {} on thread {}",
                memberId, Thread.currentThread().getName());
        renderCard(memberId);
    }
}