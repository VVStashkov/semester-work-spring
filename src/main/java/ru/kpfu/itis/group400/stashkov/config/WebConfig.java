package ru.kpfu.itis.group400.stashkov.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ru.kpfu.itis.group400.stashkov.service.converter.StringToEventStatusConverter;
import ru.kpfu.itis.group400.stashkov.service.converter.StringToMemberRoleConverter;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final StringToEventStatusConverter stringToEventStatusConverter;
    private final StringToMemberRoleConverter stringToMemberRoleConverter;

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(stringToEventStatusConverter);
        registry.addConverter(stringToMemberRoleConverter);
    }
}