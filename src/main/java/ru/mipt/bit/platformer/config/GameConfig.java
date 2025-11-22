package ru.mipt.bit.platformer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameConfig {

    @Bean
    public float movementSpeed() {
        return 0.4f;
    }

    @Bean
    public int aiTankCount() {
        return 2;
    }

    @Bean
    public boolean loadFromFile() {
        return true;
    }
}

