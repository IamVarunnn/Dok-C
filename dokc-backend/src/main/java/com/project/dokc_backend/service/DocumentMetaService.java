package com.project.dokc_backend.service;

import com.project.dokc_backend.dto.DocumentResponseDto;
import com.project.dokc_backend.entity.DocumentMetaData;
import com.project.dokc_backend.entity.DocumentStatus;
import com.project.dokc_backend.repository.DocumentMetaDataRepo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentMetaService {

    private final DocumentMetaDataRepo documentMetaDataRepo;
    private final JdbcTemplate jdbcTemplate;
    private final DocumentParserService documentParserService;
    private final DocumentIngestionService documentIngestionService;

    private static final Logger logger = LoggerFactory.getLogger(DocumentMetaService.class);


    // method to upload and parse document
    public DocumentResponseDto uploadAndProcess(MultipartFile file) {

        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        String contentType = file.getContentType() != null ? file.getContentType() :  "application/octet-stream";

        // document Meta data create
        DocumentMetaData documentMetaData = DocumentMetaData.builder()
                .filename(fileName)
                .contentType(contentType)
                .status(DocumentStatus.UPLOADING)
                .fileSize(file.getSize())
                .createdAt(LocalDateTime.now())
                .build();

        documentMetaData =  documentMetaDataRepo.save(documentMetaData);

        // parse the file
        List<Document> parsedDocs = documentParserService.parse(file);

        // ingest service
        int chunksCreated = documentIngestionService.ingest(documentMetaData, parsedDocs);

        return DocumentResponseDto.builder()
                .id(documentMetaData.getId())
                .fileName(documentMetaData.getFilename())
                .fileSize(documentMetaData.getFileSize())
                .chunksCreated(chunksCreated)
                .status(documentMetaData.getStatus())
                .message("Document have been processed and indexed successfully!")
                .build();
    }
}
