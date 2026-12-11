package com.contextops.backend.service;

import com.contextops.backend.dto.ProjectRequest;
import com.contextops.backend.dto.ProjectResponse;
import com.contextops.backend.entity.Project;
import com.contextops.backend.repository.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.contextops.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public ProjectResponse createProject(ProjectRequest request) {

        Project project = new Project();

        project.setName(request.name());
        project.setDescription(request.description());

        Project savedProject = projectRepository.save(project);

        return mapToResponse(savedProject);
    }

    public Page<ProjectResponse> getAllProjects(Pageable pageable) {

        return projectRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    public ProjectResponse getProjectById(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id: " + id
                ));

        return mapToResponse(project);
    }

    public ProjectResponse updateProject(long id, ProjectRequest request){
        Project project = projectRepository.findById(id).orElseThrow(
                ()-> new ResourceNotFoundException("Project not found with id:" + id));
        project.setName(request.name());
        project.setDescription(request.description());

        Project updatedProject = projectRepository.save(project);

        return mapToResponse(updatedProject);
    }

    public void deleteProject(Long id) {

        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Project not found with id: " + id
            );
        }

        projectRepository.deleteById(id);
    }
    private ProjectResponse mapToResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCreatedAt()
        );
    }
}