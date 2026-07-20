package com.commercex.commercex.security;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PageDeserializer extends JsonDeserializer<Page<?>> {

    @Override
    public Page<?> deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        ObjectMapper mapper = (ObjectMapper) jp.getCodec();
        JsonNode node = mapper.readTree(jp);

        // 1. Extract the content list (the actual items of the page)
        JsonNode contentNode = node.get("content");
        List<Object> content = new ArrayList<>();
        if (contentNode != null && contentNode.isArray()) {
            for (JsonNode elem : contentNode) {
                content.add(mapper.treeToValue(elem, Object.class));
            }
        }

        // 2. Extract the pagination metadata
        long totalElements = node.has("totalElements") ? node.get("totalElements").asLong() : 0;
        int pageNumber = node.has("number") ? node.get("number").asInt() : 0;
        int pageSize = node.has("size") ? node.get("size").asInt() : 1;

        // 3. Reconstruct and return the PageImpl object
        return new PageImpl<>(content, PageRequest.of(pageNumber, pageSize), totalElements);
    }
}
