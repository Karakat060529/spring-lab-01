package kz.iitu.springlab.member;

public record MemberProfileDto(
        long id,
        String fullName,
        String membershipStatus
) {
}
