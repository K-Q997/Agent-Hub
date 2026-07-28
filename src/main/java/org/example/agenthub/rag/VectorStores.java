package org.example.agenthub.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VectorStores {

    private static final Logger log = LoggerFactory.getLogger(VectorStores.class);

    // 存储：docId → 内容
    private final Map<String, String> contentStore = new ConcurrentHashMap<>();
    // 存储：docId → 向量
    private final Map<String, List<Double>> vectorStore = new ConcurrentHashMap<>();

    /**
     * 保存文档向量
     * @param docId 文档ID
     * @param content 文档内容
     * @param vector 文档向量
     */
    public void save(String docId,String content, List<Double> vector){
        contentStore.put(docId, content);
        vectorStore.put(docId, vector);
        log.info("文档已存入向量库：{}，当前总数：{}", docId, contentStore.size());

    }

    /**
     * 余弦相似度检索
     */
    public List<String> search(List<Double> queryVector, int topK) {
        // 计算查询向量与所有文档向量的余弦相似度
        Map<String, Double> scores = new HashMap<>();
        for (Map.Entry<String, List<Double>> entry : vectorStore.entrySet()) {
            double similarity = cosineSimilarity(queryVector, entry.getValue());
            scores.put(entry.getKey(), similarity);
        }

        // 按相似度排序，取 topK
        List<String> results = scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topK)
                .map(e -> contentStore.get(e.getKey()))
                .toList();

        log.info("检索到 {} 个相关片段", results.size());
        return results;
    }


    /**
     * 余弦相似度计算
     */
    private double cosineSimilarity(List<Double> vecA, List<Double> vecB) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < vecA.size(); i++) {
            dotProduct += vecA.get(i) * vecB.get(i);
            normA += vecA.get(i) * vecA.get(i);
            normB += vecB.get(i) * vecB.get(i);
        }

        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }


    /**
     * 获取存储总数
     */
    public int size() {
        return contentStore.size();
    }

}
