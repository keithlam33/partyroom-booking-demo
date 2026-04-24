package com.woodenstudio.backend.config;

import jakarta.annotation.PostConstruct;
import java.util.TimeZone;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationTimeZoneConfig {

  @PostConstruct
  void configureDefaultTimeZone() {
    TimeZone.setDefault(TimeZone.getTimeZone("Asia/Hong_Kong"));
  }
}