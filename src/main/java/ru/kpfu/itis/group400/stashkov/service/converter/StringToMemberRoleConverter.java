package ru.kpfu.itis.group400.stashkov.service.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.entity.ClubMember;
import ru.kpfu.itis.group400.stashkov.exception.MemberRoleNotFoundException;

import java.util.Arrays;

@Component
public class StringToMemberRoleConverter implements Converter<String, ClubMember.MemberRole> {

    @Override
    public ClubMember.MemberRole convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        try {
            return ClubMember.MemberRole.valueOf(source);
        } catch (IllegalArgumentException e) {
            throw new MemberRoleNotFoundException(
                    "Invalid event status: " + source +". Try any of " + Arrays.toString(ClubMember.MemberRole.values()));
        }
    }
}
