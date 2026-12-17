package com.keshavnest.keshavnest.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Configuration
@Profile("!test")
public class FirebaseConfig {

  @Bean
  FirebaseApp initializeFirebaseApp(Environment environment) throws IOException {
    String serviceAccountPath = environment.getProperty("FIREBASE_SERVICE_ACCOUNT_PATH");
    if (serviceAccountPath == null || serviceAccountPath.isBlank()) {
      throw new IllegalStateException("FIREBASE_SERVICE_ACCOUNT_PATH must be configured");
    }

    try (InputStream serviceAccount = new FileInputStream(serviceAccountPath)) {
      String databaseUrl = environment.getProperty("FIREBASE_DATABASE_URL");

      FirebaseOptions.Builder optionsBuilder =
          FirebaseOptions.builder().setCredentials(GoogleCredentials.fromStream(serviceAccount));
      if (databaseUrl != null && !databaseUrl.isBlank()) {
        optionsBuilder.setDatabaseUrl(databaseUrl);
      }
      FirebaseOptions options = optionsBuilder.build();

      if (FirebaseApp.getApps().isEmpty()) {
        FirebaseApp.initializeApp(options);
      }

      return FirebaseApp.getInstance();
    }
  }
}
