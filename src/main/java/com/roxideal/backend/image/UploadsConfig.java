package com.roxideal.backend.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.time.Duration;

@Configuration
public class UploadsConfig implements WebMvcConfigurer {

    private final String dir;

    public UploadsConfig(@Value("${app.uploads.dir}") String dir) {
        this.dir = dir;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // random names never change content, so browsers may cache for a year
        registry.addResourceHandler(ImageStorage.URL_PREFIX + "**")
                .addResourceLocations("file:" + Path.of(dir).toAbsolutePath().normalize() + "/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic());
    }
}
