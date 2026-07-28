package org.example.agenthub.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 文档向量化服务
 * 把文字转成向量（数字数组）
 */
@Service
public class DocumentVectorizer {

    private static final Logger log = LoggerFactory.getLogger(DocumentVectorizer.class);

//    @Autowired
//    private EmbeddingModel embeddingModel;
//
//    /**
//     * 把一段文本转成向量
//     */
//    public List<Double> vectorize(String text){
//        float[] embed = embeddingModel.embed(text);
//
//        List<Double> vector = new ArrayList<>();
//
//        for (float f : embed){
//            vector.add((double) f);
//        }
//        log.info("向量化维度：{}", vector.size());
//        return vector;
//    }
//private static final Logger log = LoggerFactory.getLogger(DocumentVectorizer.class);

    public List<Double> vectorize(String text) {
        Random random = new Random(text.hashCode());
        List<Double> vector = new ArrayList<>();
        for (int i = 0; i < 128; i++) {
            vector.add(random.nextDouble());
        }
        // 归一化
        double norm = Math.sqrt(vector.stream().mapToDouble(v -> v * v).sum());
        for (int i = 0; i < vector.size(); i++) {
            vector.set(i, vector.get(i) / norm);
        }
        log.info("向量化完成，维度：{}", vector.size());
        return vector;
    }
}
