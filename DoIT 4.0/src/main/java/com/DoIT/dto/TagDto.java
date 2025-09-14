package com.DoIT.dto;

import com.DoIT.model.Tag;
import lombok.Data;

@Data
public class TagDto {
    private Long id;
    private String name;

    public static TagDto fromEntity(Tag tag) {
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        return dto;
    }

    public Tag toEntity() {
        return Tag.builder()
                .id(this.id)
                .name(this.name)
                .build();
    }
}
