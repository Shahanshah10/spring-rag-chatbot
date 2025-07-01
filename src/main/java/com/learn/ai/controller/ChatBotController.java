package com.learn.ai.controller;

import com.learn.ai.service.RagChatBotService;
import com.learn.ai.service.impl.PdfReaderServiceImpl;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

@CrossOrigin("*")
@RestController
@RequestMapping("/v1.0/chat-bot")
public class ChatBotController {

    private final RagChatBotService ragChatBotService;

    @Autowired
    public ChatBotController(RagChatBotService ragChatBotService) {
        this.ragChatBotService = ragChatBotService;
    }

    @PostMapping(value = "/processPdfIntoDB", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> processPdfIntoDB(@RequestParam("file") MultipartFile multipartFile) {
        ragChatBotService.processPdfIntoDB(multipartFile);
        return ResponseEntity.ok("Successfully pdf file process into db.");
    }

    @GetMapping(value = "/start", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> chat(@RequestParam(value = "query", defaultValue = "default message") String query) {
        return ResponseEntity.ok(ragChatBotService.chat(query));
    }

    @PostMapping(value = "/chatWithAudio", produces = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> chatWithAudio(@RequestParam("file") MultipartFile multipartFile) {
        return ResponseEntity.ok(ragChatBotService.chatWithAudion(multipartFile));
    }
}
