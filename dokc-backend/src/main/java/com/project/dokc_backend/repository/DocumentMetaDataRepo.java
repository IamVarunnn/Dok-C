package com.project.dokc_backend.repository;

import com.project.dokc_backend.entity.DocumentMetaData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentMetaDataRepo extends JpaRepository<DocumentMetaData, UUID> {
}
