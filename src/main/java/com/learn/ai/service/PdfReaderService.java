package com.learn.ai.service;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public interface PdfReaderService {
    void loadPdfFileIntoDB(Resource resource);
}
