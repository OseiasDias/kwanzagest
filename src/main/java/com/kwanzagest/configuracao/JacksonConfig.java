package com.kwanzagest.configuracao;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.TimeZone;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Suporte a tipos Java 8+ (Instant, LocalDate, LocalDateTime, etc.)
        mapper.registerModule(new JavaTimeModule());

        // Datas em ISO-8601 (ex.: "2026-12-15T10:30:00Z") em vez de timestamps
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Não falhar se o JSON de entrada tiver campos desconhecidos
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        // Excluir campos nulos da resposta
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        // Timezone consistente
        mapper.setTimeZone(TimeZone.getTimeZone("UTC"));

        return mapper;
    }
}