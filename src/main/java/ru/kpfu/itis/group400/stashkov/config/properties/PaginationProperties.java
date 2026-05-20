package ru.kpfu.itis.group400.stashkov.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.pagination")
public record PaginationProperties(int club,
                                   int clubMember,
                                   int comment,
                                   int event,
                                   int eventRegistration,
                                   int tag,
                                   int topic) {
}
