package com.cmc.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cmc.common.R;
import com.cmc.dto.article.collection.CollectionUpdateDTO;
import com.cmc.entity.Article;
import com.cmc.entity.ArticleUserBehavior;
import com.cmc.entity.UserCollectionFolder;
import com.cmc.entity.UserCollectionRecord;
import com.cmc.enums.article.UserBehaviorType;
import com.cmc.enums.type.CollectionTypeEnum;
import com.cmc.mapper.ArticleMapper;
import com.cmc.mapper.ArticleUserBehaviorMapper;
import com.cmc.mapper.UserCollectionFolderMapper;
import com.cmc.mapper.UserCollectionRecordMapper;
import com.cmc.service.UserCollectionRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author C
 * @since 2025-10-17
 */
@Service
@Transactional
public class UserCollectionRecordServiceImpl extends ServiceImpl<UserCollectionRecordMapper, UserCollectionRecord> implements UserCollectionRecordService {

    @Autowired
    private UserCollectionRecordMapper userCollectionRecordMapper;
    @Autowired
    private UserCollectionFolderMapper userCollectionFolderMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleUserBehaviorMapper articleUserBehaviorMapper;



    @Override
    public R syncCollectionRecords(Long userId,Long targetId,String targetType, List<UserCollectionRecord> records) {
        if (records ==null || records.isEmpty()) {
            records = Collections.emptyList();
        }

        // 1. 前端传来的folderId集合
        Set<Long> selectedFolderIds = records.stream()
                .map(UserCollectionRecord::getFolderId)
                .collect(Collectors.toSet());

        // 2. 查询数据库中该用户该目标所有的收藏记录(包括逻辑删除的)
        List<UserCollectionRecord> existingRecords = this.list(
                new QueryWrapper<UserCollectionRecord>()
                        .eq("user_id", userId)
                        .eq("target_id", targetId)
                        .eq("target_type", targetType)
        );
        Set<Long> existingFolderIds = existingRecords.stream()
                .map(UserCollectionRecord::getFolderId)
                .collect(Collectors.toSet());

        // 3. 找出需要新增的记录(前端有,数据库没有)
        List<UserCollectionRecord> toAdd = new ArrayList<>();
        for (Long folderId : selectedFolderIds) {
            if (!existingFolderIds.contains(folderId)){
                UserCollectionRecord record = new UserCollectionRecord();
                record.setFolderId(folderId);
                record.setUserId(userId);
                record.setTargetId(targetId);
                record.setTargetType(targetType);
                //record.setIsDeleted("0");
                record.setStatus("0");
                toAdd.add(record);
            }
        }

        if (!toAdd.isEmpty()){
            this.saveBatch(toAdd);
        }

        // 4. 找出需要恢复的记录(前端有，但数据库记录已逻辑删除)
        List<UserCollectionRecord> toRecover = existingRecords.stream()
                //.filter(r -> selectedFolderIds.contains(r.getFolderId()) && "1".equals(r.getIsDeleted()))
                .collect(Collectors.toList());

        for (UserCollectionRecord r : toRecover) {
            //r.setIsDeleted("0");
        }
        if(!toRecover.isEmpty()){
            this.updateBatchById(toRecover);
        }

        // 5. 找出需要逻辑删除的记录(数据库有,但前端没有)
        List<UserCollectionRecord> toRemove = existingRecords.stream()
                //.filter(r -> !selectedFolderIds.contains(r.getFolderId()) && "0".equals(r.getIsDeleted()))
                .collect(Collectors.toList());

        if (!toRemove.isEmpty()) {
            //toRemove.forEach( r -> r.setIsDeleted("1"));
            this.updateBatchById(toRemove);
        }

        // 6.计算出该文章的收藏数 并且修改表中数据 collect_count
        int collectionCount = userCollectionRecordMapper.selectCountDistinctUser(targetId,targetType);

        // 根据枚举类型判断  然后使用对应的mapper
        CollectionTypeEnum typeEnum = CollectionTypeEnum.fromCode(targetType);
        if(typeEnum!=null){
            switch (typeEnum){
                case ARTICLE:
                    List<Article> articleList = articleMapper.selectList(new QueryWrapper<Article>()
                            .eq("id", targetId));
                    if (!articleList.isEmpty()){
                        Article article = articleList.get(0);
                        article.setCollectCount(collectionCount);
                        articleMapper.updateById(article);
                    }
                    // 记录用户行为
                    UserCollectionRecord record = userCollectionRecordMapper.selectOne(new QueryWrapper<UserCollectionRecord>()
                            .eq("user_id", userId)
                            .eq("target_id", targetId)
                            .eq("target_type", targetType)
                            .eq("status", "0"));
                    if (!ObjectUtils.isEmpty(record)){
                        // 代表用户收藏了 记录用户行为
                        ArticleUserBehavior behavior = new ArticleUserBehavior();
                        behavior.setUserId(userId)
                                .setArticleId(targetId)
                                .setBehaviorType(UserBehaviorType.COLLECT_BEHAVIOR.getType())
                                .setScore(UserBehaviorType.COLLECT_BEHAVIOR.getScore());
                        articleUserBehaviorMapper.insert(behavior);
                    }else{
                        articleUserBehaviorMapper.delete(new QueryWrapper<ArticleUserBehavior>()
                                .eq("user_id", userId)
                                .eq("article_id", targetId)
                                .eq("behavior_type", UserBehaviorType.COLLECT_BEHAVIOR.getType()));
                    }
                    break;
                case VIDEO:
                    System.out.println("关于video操作~");
                default:
                    break;
            }
        }

        return R.ok("收藏同步成功");
    }

    @Override
    public R insertCollectRecord(Long userId, Long targetId, String targetType, List<UserCollectionRecord> records) {
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R updateCollectionRecord(CollectionUpdateDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        Long targetId = dto.getTargetId();
        String targetType = dto.getTargetType();

        List<Long> newFolderIds = dto.getFolderIds();

        // 参数校验
        if(targetId == null || targetId < 0 ){
            throw new RuntimeException("内容ID不能为空!");
        }
        if (targetType == null){
            throw new RuntimeException("内容类型错误!");
        }
        if (newFolderIds == null){
            newFolderIds = new ArrayList<>();
        }

        // 去重
        newFolderIds = new ArrayList<>(
                new LinkedHashSet<>(newFolderIds)
        );

        // 查询用户原本已经收藏的文件夹ID
        List<Long> oldFolderIds = userCollectionRecordMapper.selectList(new QueryWrapper<UserCollectionRecord>()
                        .eq("user_id", userId)
                        .eq("target_id", targetId)
                        .eq("target_type", targetType))
                .stream()
                .map(UserCollectionRecord::getFolderId)
                .collect(Collectors.toList());


        // 查询提交的文件夹是否全部属于当前用户
        if(!newFolderIds.isEmpty()){
            List<UserCollectionFolder> ownedFolders = userCollectionFolderMapper.selectList(new QueryWrapper<UserCollectionFolder>()
                    .eq("user_id", userId)
                    .in("id", newFolderIds));
            List<Long> ownedFolderIds = ownedFolders.stream()
                    .map(UserCollectionFolder::getId)
                    .collect(Collectors.toList());

            if (ownedFolderIds.size() != newFolderIds.size()){
                throw new RuntimeException("存在不属于当前用户的收藏夹");
            }
        }

        // 需要新增的收藏夹
        List<Long> addFolderIds = newFolderIds.stream()
                .filter(id -> !oldFolderIds.contains(id))
                .collect(Collectors.toList());

        // 需要取消的收藏夹
        List<Long> finalNewFolderIds = newFolderIds;
        List<Long> removeFolderIds = oldFolderIds.stream()
                .filter(id -> !finalNewFolderIds.contains(id))
                .collect(Collectors.toList());

        // 批量添加新增收藏记录
        if(!addFolderIds.isEmpty()){
            List<UserCollectionRecord> addRecords = addFolderIds.stream()
                    .map(folderId -> {
                        UserCollectionRecord record = new UserCollectionRecord();
                        record.setFolderId(folderId);
                        record.setUserId(userId);
                        record.setTargetId(targetId);
                        record.setTargetType(targetType);
                        record.setStatus("0");
                        return record;
                    }).collect(Collectors.toList());
            // 批量插入
            this.saveBatch(addRecords);

            // 对新增的收藏夹  收藏数量+1
            userCollectionFolderMapper.update(new UserCollectionFolder(),
                    new UpdateWrapper<UserCollectionFolder>()
                            .in("id", addFolderIds)
                            .setSql("target_count = target_count + 1"));
        }

        // 批量删除收藏记录
        if (!removeFolderIds.isEmpty()){
            // 获取需要删除的记录id
            userCollectionRecordMapper.delete(
                    new QueryWrapper<UserCollectionRecord>()
                            .eq("user_id", userId)
                            .eq("target_id", targetId)
                            .eq("target_type", targetType)
                            .in("folder_id", removeFolderIds)
            );

            // 对删除的收藏夹 收藏数量 -1
            userCollectionFolderMapper.update(new UserCollectionFolder(),
                    new UpdateWrapper<UserCollectionFolder>()
                            .in("id",removeFolderIds)
                            .setSql("target_count = target_count -1"));
        }

        // 原来没有收藏，现在至少收藏到一个文件夹
        if (oldFolderIds.isEmpty() && !newFolderIds.isEmpty()) {
            updateTargetCollectionCount(targetId, targetType, 1);
        }

        // 原来有收藏，现在所有收藏夹都取消
        if (!oldFolderIds.isEmpty() && newFolderIds.isEmpty()) {
            updateTargetCollectionCount(targetId, targetType, -1);
        }


        return R.ok("success");
    }

    private void updateTargetCollectionCount(Long targetId,String targetType,int change){

        switch (targetType){
            case "0":
                articleMapper.updateCollectCount(targetId,change);
                break;
            default:
                throw new RuntimeException("不支持该类型");
        }

    }

}
