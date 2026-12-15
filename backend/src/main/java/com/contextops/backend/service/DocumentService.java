
package com.contextops.backend.service;

import com.contextops.backend.dto.DocumentResponse;
import com.contextops.backend.entity.Document;
import com.contextops.backend.entity.Project;
import com.contextops.backend.exception.ResourceNotFoundException;
import com.contextops.backend.repository.DocumentRepository;
import com.contextops.backend.repository.ProjectRepository;
import com.contextops.backend.storage.FileStorageService;
import java.nio.file.Path;
import java.nio.file.Files;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final FileStorageService fileStorageService;

    public DocumentService(
            DocumentRepository documentRepository,
            ProjectRepository projectRepository,
            FileStorageService fileStorageService
    ) {
        this.documentRepository = documentRepository;
        this.projectRepository = projectRepository;
        this.fileStorageService = fileStorageService;
    }

    public DocumentResponse uploadDocument(
            Long projectId,
            MultipartFile file
    ) {

        // 1. Validate the uploaded file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        // 2. Find the project
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found with id: " + projectId
                        )
                );

        // 3. Store the physical file
        String storedFilename;

        try {
            storedFilename = fileStorageService.storeFile(file);
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Failed to store uploaded file", ex
            );
        }

        try {
            // 4. Create document metadata
            Document document = new Document();

            document.setFilename(file.getOriginalFilename());
            document.setContentType(
                    file.getContentType() != null
                            ? file.getContentType()
                            : "application/octet-stream"
            );
            document.setStoragePath(storedFilename);
            document.setFileSize(file.getSize());
            document.setProject(project);

            // 5. Save metadata in PostgreSQL
            Document savedDocument = documentRepository.save(document);

            // 6. Return response
            return mapToResponse(savedDocument);

        } catch (RuntimeException ex) {

            // Remove the physical file if database persistence fails
            try {
                fileStorageService.deleteFile(storedFilename);
            } catch (IOException cleanupException) {
                ex.addSuppressed(cleanupException);
            }

            throw ex;
        }
    }

    public List<DocumentResponse> getDocumentsByProject(Long projectId) {

        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException(
                    "Project not found with id: " + projectId
            );
        }

        return documentRepository.findByProjectId(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public void deleteDocument(Long projectId, Long documentId) {

        // 1. Check whether the project exists
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException(
                    "Project not found with id: " + projectId
            );
        }

        // 2. Find the document
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document not found with id: " + documentId
                ));

        // 3. Verify that the document belongs to this project
        if (!document.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException(
                    "Document does not belong to this project"
            );
        }

        // 4. Delete the physical file
        try {
            fileStorageService.deleteFile(document.getStoragePath());
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Failed to delete document file", ex
            );
        }

        // 5. Delete the database record
        documentRepository.delete(document);
    }

    private DocumentResponse mapToResponse(Document document) {

        return new DocumentResponse(
                document.getId(),
                document.getProject().getId(),
                document.getFilename(),
                document.getContentType(),
                document.getFileSize(),
                document.getStatus(),
                document.getCreatedAt()
        );
    }
    public Path downloadDocument(Long projectId, Long documentId) {

        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException(
                    "Project not found with id: " + projectId
            );
        }

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Document not found with id: " + documentId
                        )
                );

        if (!document.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException(
                    "Document does not belong to this project"
            );
        }

        try {
            return fileStorageService.loadFile(document.getStoragePath());
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Failed to retrieve document", ex
            );
        }
    }
}
