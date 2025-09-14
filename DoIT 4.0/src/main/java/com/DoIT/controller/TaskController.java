package com.DoIT.controller;

import com.DoIT.dto.TaskDto;
import com.DoIT.model.Tag;
import com.DoIT.model.Task;
import com.DoIT.model.User;
import com.DoIT.repository.TagRepository;
import com.DoIT.repository.TaskRepository;
import com.DoIT.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    @GetMapping
    public List<TaskDto> getAllTasks(@AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return taskRepository.findAllByUserId(userId).stream()
                .map(TaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTaskById(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        Task task = findUserTask(id, userDetails);
        return ResponseEntity.ok(TaskDto.fromEntity(task));
    }

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskDto dto, @AuthenticationPrincipal UserDetails userDetails) {
        Task task = dto.toEntity();
        task.setCreatedAt(LocalDateTime.now());
        task.setUser(getUser(userDetails));

        Set<Tag> resolvedTags = dto.getTags().stream()
                .map(tagDto -> tagRepository.findById(tagDto.getId())
                        .orElseThrow(() -> new EntityNotFoundException("Tag not found: id=" + tagDto.getId())))
                .collect(Collectors.toSet());
        task.setTags(resolvedTags);

        Task saved = taskRepository.save(task);
        return ResponseEntity.ok(TaskDto.fromEntity(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable("id") Long id, @RequestBody TaskDto dto, @AuthenticationPrincipal UserDetails userDetails) {
        Task task = findUserTask(id, userDetails);
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setPriority(dto.getPriority());
        task.setDeadline(dto.getDeadline());
        task.setTags(dto.toEntity().getTags());
        return ResponseEntity.ok(TaskDto.fromEntity(taskRepository.save(task)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id, @AuthenticationPrincipal UserDetails userDetails){
        Task task = findUserTask(id, userDetails);
        taskRepository.delete(task);
        return ResponseEntity.noContent().build();
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("User not found"))
                .getId();
    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private Task findUserTask(Long taskId, UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task not found"));
        if (!task.getUser().getId().equals(userId)) {
            throw new SecurityException("Forbidden");
        }
        return task;
    }
}