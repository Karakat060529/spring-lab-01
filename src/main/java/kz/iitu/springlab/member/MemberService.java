package kz.iitu.springlab.member;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@CacheConfig(cacheNames = "member-profiles")
public class MemberService {

    private static final Logger log = LoggerFactory.getLogger(MemberService.class);

    private final Map<Long, MemberProfileDto> store = new ConcurrentHashMap<>(Map.of(
            1L, new MemberProfileDto(1L, "Amina Serik", "ACTIVE"),
            2L, new MemberProfileDto(2L, "Dias Nurpeisov", "ACTIVE")
    ));

    @Cacheable(key = "#id", unless = "#result == null")
    public MemberProfileDto profile(long id) {
        log.info("Loading member profile from source for id={}", id);
        return store.get(id);
    }

    @CacheEvict(key = "#id")
    public MemberProfileDto updateProfile(long id, String fullName, String membershipStatus) {
        MemberProfileDto updated = new MemberProfileDto(id, fullName, membershipStatus);
        store.put(id, updated);
        return updated;
    }

    @CacheEvict(key = "#id")
    public void deleteMember(long id) {
        store.remove(id);
    }
}
