
package com.contextops.backend;

import com.contextops.backend.entity.Document;
import com.contextops.backend.entity.DocumentChunk;
import com.contextops.backend.entity.Project;
import com.contextops.backend.exception.ResourceNotFoundException;
import com.contextops.backend.repository.DocumentChunkRepository;
import com.contextops.backend.repository.DocumentRepository;
import com.contextops.backend.repository.ProjectRepository;
import com.contextops.backend.service.*;
import com.contextops.backend.storage.FileStorageService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DocumentChunkRepository documentChunkRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private PdfTextExtractionService pdfTextExtractionService;

    @Mock
    private TextCleaningService textCleaningService;

    @Mock
    private TextChunkingService textChunkingService;

    @Mock
    private EmbeddingService embeddingService;

    @InjectMocks
    private DocumentService documentService;

    private Project project;
    private Document document;

    @BeforeEach
    void setUp() {

        project = new Project();
        project.setId(5L);

        document = new Document();
        document.setId(10L);
        document.setFilename("architecture.pdf");
        document.setStoragePath("abc123.pdf");
        document.setProject(project);
    }

    // Test 1: Successful document deletion
    @Test
    void deleteDocument_shouldDeleteFileAndDatabaseRecord()
            throws IOException {

        when(projectRepository.existsById(5L))
                .thenReturn(true);

        when(documentRepository.findById(10L))
                .thenReturn(Optional.of(document));

        documentService.deleteDocument(5L, 10L);

        verify(fileStorageService).deleteFile("abc123.pdf");

        verify(documentChunkRepository)
                .deleteByDocumentId(10L);

        verify(documentRepository).delete(document);
    }

    // Test 2: Project does not exist
    @Test
    void deleteDocument_shouldThrowExceptionWhenProjectDoesNotExist() {

        when(projectRepository.existsById(5L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> documentService.deleteDocument(5L, 10L)
        );

        verifyNoInteractions(documentRepository);
        verifyNoInteractions(fileStorageService);
        verifyNoInteractions(documentChunkRepository);
    }

    // Test 3: Document does not exist
    @Test
    void deleteDocument_shouldThrowExceptionWhenDocumentDoesNotExist() {

        when(projectRepository.existsById(5L))
                .thenReturn(true);

        when(documentRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> documentService.deleteDocument(5L, 10L)
        );

        verifyNoInteractions(fileStorageService);
        verifyNoInteractions(documentChunkRepository);
    }

    // Test 4: Document belongs to another project
    @Test
    void deleteDocument_shouldThrowExceptionWhenDocumentBelongsToAnotherProject() {

        when(projectRepository.existsById(5L))
                .thenReturn(true);

        Project anotherProject = new Project();
        anotherProject.setId(8L);

        document.setProject(anotherProject);

        when(documentRepository.findById(10L))
                .thenReturn(Optional.of(document));

        assertThrows(
                ResourceNotFoundException.class,
                () -> documentService.deleteDocument(5L, 10L)
        );

        verifyNoInteractions(fileStorageService);
        verifyNoInteractions(documentChunkRepository);

        verify(documentRepository, never())
                .delete(any(Document.class));
    }

    // Test 5: Physical file deletion fails
    @Test
    void deleteDocument_shouldNotDeleteDatabaseRecordWhenFileDeletionFails()
            throws IOException {

        when(projectRepository.existsById(5L))
                .thenReturn(true);

        when(documentRepository.findById(10L))
                .thenReturn(Optional.of(document));

        doThrow(new IOException("File deletion failed"))
                .when(fileStorageService)
                .deleteFile("abc123.pdf");

        assertThrows(
                UncheckedIOException.class,
                () -> documentService.deleteDocument(5L, 10L)
        );

        verify(documentRepository, never())
                .delete(any(Document.class));

        verifyNoInteractions(documentChunkRepository);
    }

    // Test 6: Upload document and save its chunks
    @Test
    void uploadDocument_shouldGenerateAndSaveChunks()
            throws IOException {

        Path tempFile = Files.createTempFile(
                "contextops-test-", ".txt"
        );

        try {

            // Arrange

            Files.writeString(
                    tempFile,
                    "This is ContextOps document content."
            );

            when(projectRepository.findById(5L))
                    .thenReturn(Optional.of(project));

            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "notes.txt",
                    "text/plain",
                    "This is ContextOps document content.".getBytes()
            );

            when(fileStorageService.storeFile(file))
                    .thenReturn("abc123.txt");

            when(fileStorageService.loadFile("abc123.txt"))
                    .thenReturn(tempFile);

            when(textCleaningService.cleanText(anyString()))
                    .thenReturn("This is ContextOps document content.");

            when(documentRepository.save(any(Document.class)))
                    .thenAnswer(invocation -> {
                        Document saved = invocation.getArgument(0);
                        saved.setId(10L);
                        return saved;
                    });

            when(textChunkingService.chunkText(anyString()))
                    .thenReturn(List.of(
                            "First chunk",
                            "Second chunk",
                            "Third chunk"
                    ));

            // Mock embedding generation (768 dimensions)

            List<Double> mockEmbedding =
                    new ArrayList<>(Collections.nCopies(768, 0.1));

            when(embeddingService.generateEmbedding(anyString()))
                    .thenReturn(mockEmbedding);

            // Act

            documentService.uploadDocument(5L, file);

            // Assert

            ArgumentCaptor<List<DocumentChunk>> captor =
                    ArgumentCaptor.forClass(List.class);

            verify(documentChunkRepository)
                    .saveAll(captor.capture());

            List<DocumentChunk> savedChunks = captor.getValue();

            assertEquals(3, savedChunks.size());

            assertEquals(0, savedChunks.get(0).getChunkIndex());
            assertEquals(1, savedChunks.get(1).getChunkIndex());
            assertEquals(2, savedChunks.get(2).getChunkIndex());

            assertEquals(
                    "First chunk",
                    savedChunks.get(0).getContent()
            );

            assertEquals(
                    10L,
                    savedChunks.get(0).getDocument().getId()
            );

            // Verify chunking

            verify(textChunkingService)
                    .chunkText("This is ContextOps document content.");

            // Verify embedding generation for all three chunks

            verify(embeddingService, times(3))
                    .generateEmbedding(anyString());

            // Verify embeddings were assigned

            assertEquals(
                    768,
                    savedChunks.get(0).getEmbedding().length
            );

            assertEquals(
                    768,
                    savedChunks.get(1).getEmbedding().length
            );

            assertEquals(
                    768,
                    savedChunks.get(2).getEmbedding().length
            );

        } finally {

            // Clean up temporary file

            Files.deleteIfExists(tempFile);
        }
    }

}
