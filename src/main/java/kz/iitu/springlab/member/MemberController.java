package kz.iitu.springlab.member;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private static final Logger log = LoggerFactory.getLogger(MemberController.class);

    private final MemberService memberService;
    private final MembershipCardService membershipCardService;

    public MemberController(MemberService memberService, MembershipCardService membershipCardService) {
        this.memberService = memberService;
        this.membershipCardService = membershipCardService;
    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<MemberProfileDto> profile(@PathVariable long id) {
        MemberProfileDto dto = memberService.profile(id);
        return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/profile")
    public MemberProfileDto update(
            @PathVariable long id,
            @RequestParam String fullName,
            @RequestParam String membershipStatus
    ) {
        return memberService.updateProfile(id, fullName, membershipStatus);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/card")
    public ResponseEntity<String> renderCard(@PathVariable long id) {
        log.info("HTTP request to render card for member {} on thread {}",
                id, Thread.currentThread().getName());
        membershipCardService.renderCard(id);
        return ResponseEntity.accepted().body("Card rendering started for member " + id);
    }

    @PostMapping("/{id}/card/self")
    public ResponseEntity<String> renderCardSelf(@PathVariable long id) {
        membershipCardService.renderCardSelfInvocation(id);
        return ResponseEntity.ok("Card rendering finished (self-invocation) for member " + id);
    }
}