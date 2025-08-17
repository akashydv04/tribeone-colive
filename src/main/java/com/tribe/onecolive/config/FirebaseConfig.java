package com.tribe.onecolive.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;

@Configuration
public class FirebaseConfig {

    @Bean
    public FirebaseApp initializeFirebaseApp() throws IOException {
        String serviceAccountPath = System.getenv("FIREBASE_SERVICE_ACCOUNT_PATH");
        if (serviceAccountPath == null) {
            serviceAccountPath = "src/main/resources/firebaseService.json";
        }
        
        FileInputStream serviceAccount = new FileInputStream(serviceAccountPath);

        String databaseUrl = System.getenv("FIREBASE_DATABASE_URL");
        if (databaseUrl == null) {
            databaseUrl = "https://home-stays-9bb05-default-rtdb.firebaseio.com";
        }

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setDatabaseUrl(databaseUrl)
                .build();

        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseApp.initializeApp(options);
        }

        return FirebaseApp.getInstance();
    }
}
