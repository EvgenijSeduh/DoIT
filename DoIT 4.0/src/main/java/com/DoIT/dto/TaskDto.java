package com.DoIT.dto;

import com.DoIT.model.Task;
import com.DoIT.model.TaskPriority;
import com.DoIT.model.TaskStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Data
public class TaskDto {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDateTime createdAt;
    private LocalDateTime deadline;
    private Set<TagDto> tags;

    public static TaskDto fromEntity(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setDeadline(task.getDeadline());
        dto.setTags(task.getTags().stream().map(TagDto::fromEntity).collect(Collectors.toSet()));
        return dto;
    }

    public Task toEntity() {
        return Task.builder()
                .id(this.id)
                .title(this.title)
                .description(this.description)
                .status(this.status)
                .priority(this.priority)
                .deadline(this.deadline)
                .tags(this.tags.stream().map(TagDto::toEntity).collect(Collectors.toSet()))
                .build();
    }
}