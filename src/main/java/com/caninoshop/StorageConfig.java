package com.caninoshop;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class StorageConfig {

    @Value("${firebase.json.path}")
    private String jsonPath;

    @Value("${firebase.json.file}")
    private String jsonFile;

    /* Se crea hasta la primera subida, para que la aplicación arranque sin la clave */
    @Bean
    @Lazy
    public Storage storage() throws IOException {

        String resourcePath = jsonPath + "/" + jsonFile;

        ClassPathResource resource =
                new ClassPathResource(resourcePath);

        try (InputStream inputStream = resource.getInputStream()) {

            GoogleCredentials credentials =
                    GoogleCredentials.fromStream(inputStream);

            return StorageOptions.newBuilder()
                    .setCredentials(credentials)
                    .build()
                    .getService();
        }
    }
}
