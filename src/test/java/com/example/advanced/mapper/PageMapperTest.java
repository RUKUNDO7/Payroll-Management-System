package com.example.advanced.mapper;

import com.example.advanced.dto.PageResponse;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageMapperTest {

    @Test
    void mapsPageMetadata() {
        Page<String> page = new PageImpl<>(
                List.of("a", "b"),
                PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "name")),
                5);

        PageResponse<String> response = PageMapper.toPageResponse(page, s -> s);

        assertEquals(2, response.getContent().size());
        assertEquals(1, response.getPage());
        assertEquals(2, response.getSize());
        assertEquals(5, response.getTotalElements());
        assertEquals(3, response.getTotalPages());
        assertFalse(response.isFirst());
        assertFalse(response.isLast());
        assertEquals(List.of("name,desc"), response.getSort());
    }
}
