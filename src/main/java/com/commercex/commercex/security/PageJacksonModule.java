package com.commercex.commercex.security;

import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

public class PageJacksonModule extends SimpleModule {

    @SuppressWarnings("unchecked")
    public PageJacksonModule() {
        super("PageJacksonModule");
        addDeserializer(Page.class, new PageDeserializer());
        addDeserializer(PageImpl.class, (JsonDeserializer) new PageDeserializer()); // <-- Cast to raw type JsonDeserializer
    }
}
