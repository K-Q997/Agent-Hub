package org.example.agenthub.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 文档加载器：文本切片
 */
@Service
public class DocumentLoader {

    private static final Logger log = LoggerFactory.getLogger(DocumentLoader.class);
    private static final int CHUNK_SIZE = 300;  // 每段 300 字

    /**
     * 加载文本并切片
     */
    public List<String> loadAndChunk(String text) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            chunks.add(text.substring(start, end));
            start = end;
        }
        log.info("切片完成，共 {} 段", chunks.size());
        return chunks;
    }
}
