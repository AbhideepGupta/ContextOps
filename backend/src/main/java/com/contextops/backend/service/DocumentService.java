
package com.contextops.backend.service;

import com.contextops.backend.dto.DocumentResponse;
import com.contextops.backend.entity.Document;
import com.contextops.backend.entity.DocumentChunk;
import com.contextops.backend.entity.Project;
import com.contextops.backend.exception.ResourceNotFoundException;
import com.contextops.backend.repository.DocumentChunkRepository;
import com.contextops.backend.repository.DocumentRepository;
import com.contextops.backend.repository.ProjectRepository;
import com.contextops.backend.storage.FileStorageService;
import com.contextops.backend.service.EmbeddingService;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Set;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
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
    private final DocumentChunkRepository documentChunkRepository;
    private final ProjectRepository projectRepository;
    private final FileStorageService fileStorageService;
    private final PdfTextExtractionService pdfTextExtractionService;
    private final TextCleaningService textCleaningService;
    private final TextChunkingService textChunkingService;
    private final EmbeddingService embeddingService;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "txt");

    public DocumentService(
            DocumentRepository documentRepository,
            ProjectRepository projectRepository,
            DocumentChunkRepository documentChunkRepository,
            FileStorageService fileStorageService,
            PdfTextExtractionService pdfTextExtractionService,
            TextCleaningService textCleaningService,
            TextChunkingService textChunkingService,
            EmbeddingService embeddingService
    ) {
        this.documentRepository = documentRepository;
        this.projectRepository = projectRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.fileStorageService = fileStorageService;
        this.pdfTextExtractionService = pdfTextExtractionService;
        this.textCleaningService = textCleaningService;
        this.textChunkingService = textChunkingService;
        this.embeddingService = embeddingService;
    }

    @Transactional
    public DocumentResponse uploadDocument(
            Long projectId,
            MultipartFile file
    ) {
        validateFile(file);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found with id: " + projectId
                        )
                );

        String storedFilename;

        try {
            storedFilename = fileStorageService.storeFile(file);
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Failed to store uploaded file", ex
            );
        }

        try {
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

            Path filePath = fileStorageService.loadFile(storedFilename);

            if ("application/pdf".equals(document.getContentType())) {

                String extractedText =
                        pdfTextExtractionService.extractText(filePath);

                document.setExtractedText(extractedText);
                String cleanedText = textCleaningService.cleanText(extractedText);

                document.setCleanedText(cleanedText);

            } else if ("text/plain".equals(document.getContentType())) {

                String extractedText = Files.readString(
                        filePath,
                        StandardCharsets.UTF_8
                );

                document.setExtractedText(extractedText);
                String cleanedText = textCleaningService.cleanText(extractedText);

                document.setCleanedText(cleanedText);
            }

            Document savedDocument = documentRepository.save(document);
            saveDocumentChunks(savedDocument);

            return mapToResponse(savedDocument);

        } catch (RuntimeException ex) {

            cleanupStoredFile(storedFilename, ex);
            throw ex;

        } catch (IOException ex) {

            UncheckedIOException exception = new UncheckedIOException(
                    "Failed to process uploaded document", ex
            );

            cleanupStoredFile(storedFilename, exception);
            throw exception;
        }
    }

    private void cleanupStoredFile(String storedFilename, Exception ex) {
        try {
            fileStorageService.deleteFile(storedFilename);
        } catch (IOException cleanupException) {
            ex.addSuppressed(cleanupException);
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
    @Transactional
    public void deleteDocument(Long projectId, Long documentId) {


        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException(
                    "Project not found with id: " + projectId
            );
        }

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document not found with id: " + documentId
                ));

        if (!document.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException(
                    "Document does not belong to this project"
            );
        }
        try {
            fileStorageService.deleteFile(document.getStoragePath());
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Failed to delete document file", ex
            );
        }

        documentChunkRepository.deleteByDocumentId(documentId);
        documentRepository.delete(document);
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

    private void validateFile(MultipartFile file) {


        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }


        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 10 MB"
            );
        }


        String filename = file.getOriginalFilename();

        if (filename == null || !filename.contains(".")) {
            throw new IllegalArgumentException("Invalid filename");
        }

        String extension = filename.substring(
                filename.lastIndexOf('.') + 1
        ).toLowerCase(Locale.ROOT);


        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Only PDF and TXT files are allowed"
            );
        }


        String contentType = file.getContentType();

        if (extension.equals("pdf") &&
                !"application/pdf".equals(contentType)) {
            throw new IllegalArgumentException("Invalid PDF content type");
        }

        if (extension.equals("txt") &&
                !"text/plain".equals(contentType)) {
            throw new IllegalArgumentException("Invalid TXT content type");
        }
        if (extension.equals("pdf")) {
            validatePdfContent(file);
        }
    }
    private void validatePdfContent(MultipartFile file) {
        try {
            byte[] header = file.getBytes();

            if (header.length < 5 ||
                    header[0] != '%' ||
                    header[1] != 'P' ||
                    header[2] != 'D' ||
                    header[3] != 'F' ||
                    header[4] != '-') {

                throw new IllegalArgumentException(
                        "File does not contain a valid PDF signature"
                );
            }

        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Could not read uploaded file", ex
            );
        }
    }
    private void saveDocumentChunks(Document document) {

        List<String> chunks = textChunkingService.chunkText(
                document.getCleanedText()
        );

        List<DocumentChunk> documentChunks = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            String chunkContent = chunks.get(i);

            // Generate embedding for this chunk
            List<Double> embeddingValues =
                    embeddingService.generateEmbedding(
                            "search_document: " + chunkContent
                    );

            // Convert List<Double> to float[]
            float[] embedding = new float[embeddingValues.size()];

            for (int j = 0; j < embeddingValues.size(); j++) {
                embedding[j] = embeddingValues.get(j).floatValue();
            }

            DocumentChunk documentChunk = new DocumentChunk();

            documentChunk.setDocument(document);
            documentChunk.setChunkIndex(i);
            documentChunk.setContent(chunkContent);
            documentChunk.setEmbedding(embedding);

            documentChunks.add(documentChunk);
        }

        documentChunkRepository.saveAll(documentChunks);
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
}
