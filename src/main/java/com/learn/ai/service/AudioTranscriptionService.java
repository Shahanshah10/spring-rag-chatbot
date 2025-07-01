package com.learn.ai.service;

import org.springframework.stereotype.Component;

@Component
public interface AudioTranscriptionService {
    String transcribeAudio(String file);
    byte[] convertTextToSpeech(String text);
}
