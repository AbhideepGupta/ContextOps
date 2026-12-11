
package com.contextops.backend;

import com.contextops.backend.dto.ProjectRequest;
import com.contextops.backend.dto.ProjectResponse;
import com.contextops.backend.entity.Project;
import com.contextops.backend.exception.ResourceNotFoundException;
import com.contextops.backend.repository.ProjectRepository;
import com.contextops.backend.service.ProjectService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void createProject_shouldReturnSavedProject() {

        // Arrange: Prepare the input
        ProjectRequest request = new ProjectRequest(
                "ContextOps",
                "Engineering intelligence platform"
        );

        Project savedProject = new Project();
        savedProject.setId(1L);
        savedProject.setName("ContextOps");
        savedProject.setDescription("Engineering intelligence platform");

        // Tell Mockito what the repository should return
        when(projectRepository.save(any(Project.class)))
                .thenReturn(savedProject);

        // Act: Execute the method being tested
        ProjectResponse response = projectService.createProject(request);

        // Assert: Verify the result
        assertEquals(1L, response.id());
        assertEquals("ContextOps", response.name());

        // Verify repository save was called once
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void getProjectById_shouldThrowExceptionWhenProjectDoesNotExist() {

        when(projectRepository.findById(99L))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.getProjectById(99L)
        );

        verify(projectRepository, times(1)).findById(99L);
    }

    @Test
    void updateProject_shouldUpdateExistingProject() {

        // Arrange: Existing project in the database
        Project existingProject = new Project();
        existingProject.setId(1L);
        existingProject.setName("Old Name");
        existingProject.setDescription("Old Description");

        // New data coming from the user
        ProjectRequest request = new ProjectRequest(
                "ContextOps Updated",
                "Updated engineering intelligence platform"
        );

        // Mock repository behaviour
        when(projectRepository.findById(1L))
                .thenReturn(java.util.Optional.of(existingProject));

        when(projectRepository.save(any(Project.class)))
                .thenReturn(existingProject);

        // Act: Update the project
        ProjectResponse response = projectService.updateProject(1L, request);

        // Assert: Verify updated values
        assertEquals("ContextOps Updated", response.name());
        assertEquals(
                "Updated engineering intelligence platform",
                response.description()
        );

        verify(projectRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).save(existingProject);
    }

    @Test
    void deleteProject_shouldDeleteExistingProject() {

        // Arrange: Project exists
        when(projectRepository.existsById(1L))
                .thenReturn(true);

        // Act: Delete the project
        projectService.deleteProject(1L);

        // Assert: Verify deletion
        verify(projectRepository, times(1)).existsById(1L);
        verify(projectRepository, times(1)).deleteById(1L);
    }
}
