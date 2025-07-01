package com.learn.ai.config;

import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.SpeechSettings;
import com.google.cloud.texttospeech.v1.TextToSpeechClient;
import com.google.cloud.texttospeech.v1.TextToSpeechSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;

@Configuration
public class GoogleCloudConfig {

    private static final String CREDENTIALS_PATH = "/Users/zawals/git/spring-ai/spring-rag-chatbot/src/main/resources/google-credentials.json";

    @Bean
    public GoogleCredentials googleCredentials() throws IOException {
        return GoogleCredentials.fromStream(new FileInputStream(CREDENTIALS_PATH));
    }

    @Bean
    public SpeechClient speechClient(GoogleCredentials googleCredentials) throws IOException {
        SpeechSettings speechSettings = SpeechSettings.newBuilder()
                .setCredentialsProvider(() -> googleCredentials)
                .build();
        return SpeechClient.create(speechSettings);
    }

    @Bean
    public TextToSpeechClient textToSpeechClient(GoogleCredentials googleCredentials) throws IOException {
        TextToSpeechSettings settings = TextToSpeechSettings.newBuilder()
                .setCredentialsProvider(FixedCredentialsProvider.create(googleCredentials))
                .build();
        return TextToSpeechClient.create(settings);
    }

}
