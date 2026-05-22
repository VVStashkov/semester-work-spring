package ru.kpfu.itis.group400.stashkov.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ru.kpfu.itis.group400.stashkov.service.converter.StringToEventStatusConverter;
import ru.kpfu.itis.group400.stashkov.service.converter.StringToMemberRoleConverter;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final StringToEventStatusConverter stringToEventStatusConverter;
    private final StringToMemberRoleConverter stringToMemberRoleConverter;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(stringToEventStatusConverter);
        registry.addConverter(stringToMemberRoleConverter);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}