
package com.contextops.backend;

import com.contextops.backend.entity.Document;
import com.contextops.backend.entity.Project;
import com.contextops.backend.exception.ResourceNotFoundException;
import com.contextops.backend.repository.DocumentRepository;
import com.contextops.backend.repository.ProjectRepository;
import com.contextops.backend.service.DocumentService;
import com.contextops.backend.storage.FileStorageService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InOrder;

import java.io.IOException;
import java.io.UncheckedIOException;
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
    private FileStorageService fileStorageService;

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
    void deleteDocument_shouldDeleteFileAndDatabaseRecord() throws IOException {

        when(projectRepository.existsById(5L)).thenReturn(true);

        when(documentRepository.findById(10L))
                .thenReturn(Optional.of(document));

        documentService.deleteDocument(5L, 10L);

        // Verify physical file deletion
        verify(fileStorageService).deleteFile("abc123.pdf");

        // Verify database record deletion
        verify(documentRepository).delete(document);
    }

    // Test 2: Project does not exist
    @Test
    void deleteDocument_shouldThrowExceptionWhenProjectDoesNotExist() {

        when(projectRepository.existsById(5L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> documentService.deleteDocument(5L, 10L)
        );

        verifyNoInteractions(documentRepository);
        verifyNoInteractions(fileStorageService);
    }

    // Test 3: Document does not exist
    @Test
    void deleteDocument_shouldThrowExceptionWhenDocumentDoesNotExist() {

        when(projectRepository.existsById(5L)).thenReturn(true);

        when(documentRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> documentService.deleteDocument(5L, 10L)
        );

        verifyNoInteractions(fileStorageService);
    }

    // Test 4: Document belongs to another project
    @Test
    void deleteDocument_shouldThrowExceptionWhenDocumentBelongsToAnotherProject() {

        when(projectRepository.existsById(5L)).thenReturn(true);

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
        verify(documentRepository, never()).delete(any(Document.class));
    }

    // Test 5: Physical file deletion fails
    @Test
    void deleteDocument_shouldNotDeleteDatabaseRecordWhenFileDeletionFails() throws IOException {

        when(projectRepository.existsById(5L)).thenReturn(true);

        when(documentRepository.findById(10L))
                .thenReturn(Optional.of(document));

        doThrow(new IOException("File deletion failed"))
                .when(fileStorageService)
                .deleteFile("abc123.pdf");

        assertThrows(
                UncheckedIOException.class,
                () -> documentService.deleteDocument(5L, 10L)
        );

        // Database record should remain
        verify(documentRepository, never()).delete(any(Document.class));
    }
}
