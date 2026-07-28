//package org.example.agenthub.rag;
//
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//import redis.clients.jedis.JedisPooled;
//import redis.clients.jedis.search.FTCreateParams;
//import redis.clients.jedis.search.IndexDataType;
//import redis.clients.jedis.search.Query;
//import redis.clients.jedis.search.SearchResult;
//import redis.clients.jedis.search.schemafields.TextField;
//import redis.clients.jedis.search.schemafields.VectorField;
//import redis.clients.jedis.search.schemafields.SchemaField;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//// ... existing code ...
//
//
///**
// * 向量数据库服务
// */
//@Service
//public class VectorStore {
//
//    private static final Logger log = LoggerFactory.getLogger(VectorStore.class);
//
//    private static final String INDEX_NAME = "rag_docs";
//
//    private final JedisPooled jedis = new JedisPooled("localhost", 6379);
//
//    public VectorStore() {
//        // 创建向量索引（如果不存在）
//        createIndexIfNotExists();
//    }
//
////    private void createIndexIfNotExists() {
////        try {
////            jedis.ftInfo(INDEX_NAME);
////            log.info("向量索引已存在");
////        } catch (Exception e) {
////            String schema = SchemaBuilder.builder()
////                    .addTextField("content", 1.0)
////                    .addVectorField("embedding", Schema.VectorField.VectorAlgo.FLAT, 1536)
////                    .build()
////                    .toString();
////            jedis.ftCreate(INDEX_NAME, FTCreateParams.createParams(), schema);
////            log.info("向量索引创建成功");
////        }
////    }
//
//    private void createIndexIfNotExists() {
//        try {
//            jedis.ftInfo(INDEX_NAME);
//            log.info("向量索引已存在");
//        } catch (Exception e) {
////            Map<String, Object> attr = new HashMap<>();
////            attr.put("TYPE", "FLOAT32");
////            attr.put("DIM", 1536);
////            attr.put("DISTANCE_METRIC", "COSINE");
//
//            List<SchemaField> fields = new ArrayList<>();
//            fields.add(TextField.of("$.content").as("content"));
////            fields.add(new VectorField("embedding", "FLAT", attr));
//
//            fields.add(new VectorField("embedding", "FLAT", Map.of(
//                    "TYPE", "FLOAT32",
//                    "DIM", "1536",
//                    "DISTANCE_METRIC", "COSINE"
//            )));
//
////            fields.add(new VectorField("embedding", VectorField.VectorAlgo.FLAT, 1536,
////                    Map.of("DISTANCE_METRIC", "COSINE")));
//
//            jedis.ftCreate(INDEX_NAME,
//                    FTCreateParams.createParams()
//                            .on(IndexDataType.JSON)
//                            .addPrefix("rag:"),
//                    fields.toArray(new SchemaField[0]));
//            log.info("向量索引创建成功");
//        }
//    }
//
//    /**
//     * 存储文档片段及其向量
//     */
////    public void store(String docId, String content, List<Double> vector) {
////        Map<String, Object> fields = new HashMap<>();
////        fields.put("content", content);
////        fields.put("embedding", vectorToBytes(vector));
////        jedis.hset(docId, fields);
////        log.info("文档已存入向量库：{}", docId);
////    }
//
//
//    /**
//     * 存储文档片段及其向量
//     */
//    public void store(String docId, String content, List<Double> vector) {
//        String key = "rag:" + docId;
//        Map<String, Object> doc = new HashMap<>();
//        doc.put("content", content);
//        doc.put("embedding", vectorToFloatArray(vector));
//        jedis.jsonSet(key, doc);
//        log.info("文档已存入向量库：{}", docId);
//    }
//    /**
//     * 相似度搜索
//     */
////    public List<String> search(List<Double> queryVector, int topK) {
////        String query = String.format(
////                "*=>[KNN %d @embedding $vec AS score]",
////                topK
////        );
////        Query q = new Query(query)
////                .addParam("vec", vectorToBytes(queryVector))
////                .setSortBy("score", true)
////                .dialect(2);
////
////        List<redis.clients.jedis.search.Document> results = jedis.ftSearch(INDEX_NAME, q).getDocuments();
////        List<String> contents = new ArrayList<>();
////        for (redis.clients.jedis.search.Document doc : results) {
////            contents.add(doc.getString("content"));
////        }
////        log.info("检索到 {} 个相关片段", contents.size());
////        return contents;
////    }
//    public List<String> search(List<Double> queryVector, int topK) {
//        float[] vec = vectorToFloatArray(queryVector);
//
//        String queryStr = String.format("(*)=>[KNN %d @embedding $vec AS score]", topK);
//        Query q = new Query(queryStr)
//                .addParam("vec", vec)
//                .setSortBy("score", true)
//                .returnFields("content", "score")
//                .dialect(2);
//
//        SearchResult result = jedis.ftSearch(INDEX_NAME, q);
//        List<String> contents = new ArrayList<>();
//        for (redis.clients.jedis.search.Document doc : result.getDocuments()) {
//            Object content = doc.get("content");
//            if (content instanceof byte[] bytes) {
//                contents.add(new String(bytes));
//            } else if (content != null) {
//                contents.add(content.toString());
//            }
//        }
//        log.info("检索到 {} 个相关片段", contents.size());
//        return contents;
//    }
//
//    private float[] vectorToFloatArray(List<Double> vector) {
//        float[] arr = new float[vector.size()];
//        for (int i = 0; i < vector.size(); i++) {
//            arr[i] = vector.get(i).floatValue();
//        }
//        return arr;
//    }
//
////    private byte[] vectorToBytes(List<Double> vector) {
////        byte[] bytes = new byte[vector.size() * 4];
////        for (int i = 0; i < vector.size(); i++) {
////            int bits = Float.floatToIntBits(vector.get(i).floatValue());
////            bytes[i * 4] = (byte) (bits >> 24);
////            bytes[i * 4 + 1] = (byte) (bits >> 16);
////            bytes[i * 4 + 2] = (byte) (bits >> 8);
////            bytes[i * 4 + 3] = (byte) (bits);
////        }
////        return bytes;
////    }
//
//}
