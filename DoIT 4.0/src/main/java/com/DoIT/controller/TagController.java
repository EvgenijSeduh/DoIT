package com.DoIT.controller;

import com.DoIT.dto.TagDto;
import com.DoIT.model.Tag;
import com.DoIT.model.User;
import com.DoIT.repository.TagRepository;
import com.DoIT.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<TagDto> getAllTags() {
        return tagRepository.findAll().stream()
                .map(TagDto::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagDto> getTagById(@PathVariable Long id) {
        return tagRepository.findById(id)
                .map(TagDto::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TagDto> createTag(@RequestBody TagDto tagDto, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userDetails.getUsername()));

        Tag tag = tagDto.toEntity();
        tag.setUser(user);

        Tag saved = tagRepository.save(tag);
        return ResponseEntity.ok(TagDto.fromEntity(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagDto> updateTag(@PathVariable("id") Long id, @RequestBody TagDto updatedDto, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userDetails.getUsername()));

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tag not found: id=" + id));

        if (!tag.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }

        tag.setName(updatedDto.getName());
        Tag saved = tagRepository.save(tag);
        return ResponseEntity.ok(TagDto.fromEntity(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable("id") Long id, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userDetails.getUsername()));

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tag not found: id=" + id));

        if (!tag.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }

        tagRepository.delete(tag);
        return ResponseEntity.noContent().build();
    }
}