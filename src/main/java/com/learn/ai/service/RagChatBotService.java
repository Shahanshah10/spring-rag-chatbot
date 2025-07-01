package com.learn.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;

@Slf4j
@Service
public class RagChatBotService {


    private final ChatClient chatClient;
    private final PdfReaderService pdfReaderService;
    private final AudioTranscriptionService audioTranscriptionService;

    @Autowired
    public RagChatBotService(ChatClient chatClient,
                             PdfReaderService pdfReaderService,
                             AudioTranscriptionService audioTranscriptionService) {
        this.chatClient = chatClient;
        this.pdfReaderService = pdfReaderService;
        this.audioTranscriptionService = audioTranscriptionService;

    }

    public void processPdfIntoDB(MultipartFile multipartFile) {
        try {
            Resource resource = new ByteArrayResource(multipartFile.getBytes()) {
                @Override
                public String getFilename() {
                    return multipartFile.getOriginalFilename();
                }
            };
            pdfReaderService.loadPdfFileIntoDB(resource);
        } catch (Exception exception) {
            log.error("Exception occurred while reading file: ", exception);
        }

    }

    public String chat(String query) {
        return chatPrompt(query);
    }

    public byte[] chatWithAudion(MultipartFile multipartFile) {
        try {
            File temp = File.createTempFile("audio", ".wav");
            try (FileOutputStream fos = new FileOutputStream(temp)) {
                fos.write(multipartFile.getBytes());
            }
            String chatFromAudio = audioTranscriptionService.transcribeAudio(temp.getAbsolutePath());
            log.info("Text generated from audio : {}", chatFromAudio);
            String response = chatPrompt(chatFromAudio);
            return audioTranscriptionService.convertTextToSpeech(response);

        } catch (Exception exception) {
            log.error("Exception occurred : {}", exception.getMessage());
            return null;
        }
    }

    private String chatPrompt(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call().content();
    }
}
