package org.example.agenthub.memory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 对话记忆管理器
 */
@Component
public class ConversationMemory {


    private static final int MAX_MEMORY_SIZE = 10;
    private static final String MEMORY_KEY = "conversation_memory";

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 保存第一条对话记录
     * @param sessionId 会话ID
     * @param message 对话内容
     */
    public void save(String sessionId, String message){
        String key = MEMORY_KEY + ":" + sessionId;
        redisTemplate.opsForList().rightPush(key, message);

        Long size = redisTemplate.opsForList().size(key);
        if (size != null && size > MAX_MEMORY_SIZE){
            redisTemplate.opsForList().trim(key, size - MAX_MEMORY_SIZE, size - 1);
        }
    }

    /**
     * 获取所有对话记录
     * @param sessionId 会话ID
     * @return 对话记录列表
     */
    public List<String> getAll(String sessionId){
        String key = MEMORY_KEY + ":" + sessionId;
        List<String> list = redisTemplate.opsForList().range(key, 0, -1);
        return list != null ? list : new ArrayList<>();
    }

    /**
     * 清空对话记录
     * @param sessionId 会话ID
     */
    public void clear(String sessionId){
        String key = MEMORY_KEY + ":" + sessionId;
        redisTemplate.delete(key);
    }

}
