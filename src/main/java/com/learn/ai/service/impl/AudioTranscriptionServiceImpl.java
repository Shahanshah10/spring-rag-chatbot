package com.learn.ai.service.impl;

import com.google.cloud.speech.v1.*;
import com.google.cloud.texttospeech.v1.*;
import com.google.protobuf.ByteString;
import com.learn.ai.service.AudioTranscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;


@Service
public class AudioTranscriptionServiceImpl implements AudioTranscriptionService {

    private final SpeechClient speechClient;
    private final TextToSpeechClient textToSpeechClient;

    @Autowired
    public AudioTranscriptionServiceImpl(SpeechClient speechClient, TextToSpeechClient textToSpeechClient) {
        this.speechClient = speechClient;
        this.textToSpeechClient = textToSpeechClient;
    }

    @Override
    public String transcribeAudio(String file) {
        try {
            ByteString audioBytes = ByteString.readFrom(new FileInputStream(file));
            RecognitionConfig config = RecognitionConfig.newBuilder()
                    .setEncoding(RecognitionConfig.AudioEncoding.MP3)
                    .setLanguageCode("en-US")
                    .setSampleRateHertz(16000)
                    .build();
            RecognitionAudio audio = RecognitionAudio.newBuilder()
                    .setContent(audioBytes)
                    .build();
            RecognizeResponse response = speechClient.recognize(config, audio);
            StringBuilder transcription = new StringBuilder();
            for (SpeechRecognitionResult result : response.getResultsList()) {
                SpeechRecognitionAlternative alternative = result.getAlternativesList().getFirst();
                transcription.append(alternative.getTranscript()).append("\n");
            }

            return transcription.toString().trim();
        } catch (Exception exception) {

            return "";
        }

    }

    @Override
    public byte[] convertTextToSpeech(String text) {
        SynthesisInput input = SynthesisInput.newBuilder().setText(text).build();
        VoiceSelectionParams voice = VoiceSelectionParams.newBuilder().setLanguageCode("en-US")
                .setSsmlGender(SsmlVoiceGender.NEUTRAL).build();
        AudioConfig audioConfig = AudioConfig.newBuilder().setAudioEncoding(AudioEncoding.MP3).build();
        SynthesizeSpeechResponse response = textToSpeechClient.synthesizeSpeech(input, voice, audioConfig);
        return response.getAudioContent().toByteArray();
    }

}
