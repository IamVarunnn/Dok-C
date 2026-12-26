package com.project.dokc_backend.dto;

import com.project.dokc_backend.entity.DocumentStatus;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;


@Data
@Builder
public class DocumentResponseDto {

    private UUID id;
    private String fileName;
    private Long fileSize;
    private DocumentStatus status;
    private Integer chunksCreated;
    private String message;

}
