package com.project.dokc_backend.service;

import com.project.dokc_backend.config.AppProperties;
import com.project.dokc_backend.entity.DocumentMetaData;
import com.project.dokc_backend.entity.DocumentStatus;
import com.project.dokc_backend.exception.DocumentProcessingException;
import com.project.dokc_backend.repository.DocumentMetaDataRepo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DocumentIngestionService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;
    private final DocumentMetaDataRepo documentMetaDataRepo;
    private final AppProperties appProperties;

    public int ingest(DocumentMetaData documentMetaData, List<Document> parsedDocs) {

        logger.info("Ingesting document [id = {}, name = {}, pages = {}]", documentMetaData.getId(), documentMetaData.getFilename(), documentMetaData.getFileSize());


        try {

            documentMetaData.setStatus(DocumentStatus.PROCESSING);
            documentMetaData.setTotalPages(parsedDocs.size());

            // 1. Text Chunking using Token Text Splitter

            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(appProperties.getRag().getChunkSize())
                    .withMinChunkSizeChars(appProperties.getRag().getMinChunkSizeChars())
                    .withMinChunkLengthToEmbed(appProperties.getRag().getMinChunkLengthToEmbed())
                    .withMaxNumChunks(appProperties.getRag().getMaxNumChunks())
                    .withKeepSeparator(true)
                    .build();

            List<Document> chunks =  splitter.apply(parsedDocs);

            if(chunks.isEmpty()){
                documentMetaData.setStatus(DocumentStatus.FAILED);
                documentMetaData.setErrorMessage("Document appears to be empty or unscannable");
                documentMetaDataRepo.save(documentMetaData);
                return 0;
            }

            // 2. MetaData Enrichment on each chunk

            List<Document> enrichedChunks = new ArrayList<>();

            for(int i = 0; i < chunks.size(); i++){
                Document chunk = chunks.get(i);
                Map<String, Object> enrichedMetaData = new HashMap<>(chunk.getMetadata());
                enrichedMetaData.put("documentId", documentMetaData.getId().toString());
                enrichedMetaData.put("fileName", documentMetaData.getFilename());
                enrichedMetaData.put("contentType", documentMetaData.getContentType());
                enrichedMetaData.put("chunkIndex", i);

                // Preserve or calculate page number if available

                Object pageNumber = chunk.getMetadata().get("page_number");
                if(pageNumber == null){
                    pageNumber = chunk.getMetadata().get("page_number");
                }

                if(pageNumber != null){
                    enrichedMetaData.put("pageNumber", pageNumber);
                }

                Document enrichedDoc = new Document(chunk.getText(), enrichedMetaData);
                enrichedChunks.add(enrichedDoc);

            }

            // 3. Write chunks and embedding to PgVector
            logger.info("Writing {} vector chunks to PgVectorStore for document: {}", enrichedChunks, documentMetaData.getFilename());
            vectorStore.add(enrichedChunks);

            // 4.Update document status to index
            documentMetaData.setStatus(DocumentStatus.INDEXED);
            documentMetaData.setTotalChunks(enrichedChunks.size());
            documentMetaData.setErrorMessage(null);
            documentMetaDataRepo.save(documentMetaData);
            logger.info("Successfully indexed document [id = {}, name = {}, chunks = {}]", documentMetaData.getId(), documentMetaData.getFilename(), enrichedChunks.size());

            return  enrichedChunks.size();
        }
        catch (Exception e){
            logger.error("Failed to ingest document into vector store: {}", documentMetaData.getFilename(), e);
            documentMetaData.setStatus(DocumentStatus.FAILED);
            documentMetaData.setErrorMessage(e.getMessage());
            documentMetaDataRepo.save(documentMetaData);
            throw new DocumentProcessingException("Failed to index document: " + e.getMessage(), e);

        }
    }
}
