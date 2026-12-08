package com.cmc.rocketmq.consumer;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cmc.entity.Article;
import com.cmc.entity.ArticleUserBehavior;
import com.cmc.entity.UserLikeRecord;
import com.cmc.enums.article.UserBehaviorType;
import com.cmc.mapper.ArticleMapper;
import com.cmc.mapper.ArticleUserBehaviorMapper;
import com.cmc.rocketmq.message.LikeMessage;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

@RocketMQMessageListener(
        topic = "article-like-topic",
        consumerGroup = "like-consumer"
)
@Component
@ConditionalOnProperty(
        name = "project.mq.enable",
        havingValue = "true"
)
public class LikeConsumer implements RocketMQListener<LikeMessage> {


    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleUserBehaviorMapper articleUserBehaviorMapper;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Override
    @Transactional
    public void onMessage(LikeMessage msg) {

        Long userId = msg.getUserId();
        Long targetId = msg.getTargetId();
        String targetType = msg.getTargetType();
        // 数据库操作
        // 查询数据库是否有这条记录




    }
}
