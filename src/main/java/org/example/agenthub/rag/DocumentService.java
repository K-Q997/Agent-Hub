package org.example.agenthub.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    @Autowired
    private DocumentLoader documentLoader;

    @Autowired
    private VectorStores vectorStores;

    @Autowired
    private DocumentVectorizer documentVectorizer;


    public int uploadText(String text, String docName) {
        List<String> chunks = documentLoader.loadAndChunk(text);
        for (int i = 0; i < chunks.size(); i++) {
            String docId = docName + "_" + i;
            List<Double> vector = documentVectorizer.vectorize(chunks.get(i));
            vectorStores.save(docId, chunks.get(i), vector);
        }
        log.info("文档 {} 存入完成，共 {} 段", docName, chunks.size());
        return chunks.size();
    }

    public List<String> search(String query, int topK) {
        List<Double> queryVector = documentVectorizer.vectorize(query);
        return vectorStores.search(queryVector, topK);
    }
}
