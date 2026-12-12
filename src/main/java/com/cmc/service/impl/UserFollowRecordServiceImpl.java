package com.cmc.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cmc.common.R;
import com.cmc.entity.UserFollowRecord;
import com.cmc.entity.Users;
import com.cmc.mapper.ArticleMapper;
import com.cmc.mapper.UserFollowRecordMapper;
import com.cmc.mapper.UsersMapper;
import com.cmc.service.UserFollowRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cmc.vo.user.UserFollowRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author C
 * @since 2025-10-21
 */
@Service
@Transactional
public class UserFollowRecordServiceImpl extends ServiceImpl<UserFollowRecordMapper, UserFollowRecord> implements UserFollowRecordService {

    @Autowired
    private UserFollowRecordMapper userFollowRecordMapper;
    @Autowired
    private UsersMapper usersMapper;

    /**
     * 用户关注操作
     * @param followeeId 被关注者的ID
     * @return R
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R syncUserFollowRecord(Long followeeId) {
        Long userId = StpUtil.getLoginIdAsLong();
        // 不能关注自己
        if (userId.equals(followeeId)){
            return R.error("不能关注自己!");
        }
        // 判断目标用户是否存在
        Users targetUser = usersMapper.selectById(followeeId);
        if (targetUser == null){
            return R.error("用户不存在!");
        }
        // 1. 查询表中是否有这条记录
        LambdaQueryWrapper<UserFollowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollowRecord::getFollowerId,userId)
                .eq(UserFollowRecord::getFolloweeId,followeeId);
        UserFollowRecord record = userFollowRecordMapper.selectOne(wrapper);
        boolean isFollow;
        if (record == null){
            //添加关注
            UserFollowRecord userFollowRecord = new UserFollowRecord();
            userFollowRecord.setFollowerId(userId);
            userFollowRecord.setFolloweeId(followeeId);
            userFollowRecord.setStatus("0");
            userFollowRecord.setRemark("");
            userFollowRecordMapper.insert(userFollowRecord);

            //被关注者 粉丝数 +1
            usersMapper.increaseFansCount(followeeId);

            //关注者 关注数 +1
            usersMapper.increaseFollowCount(userId);

            isFollow = true;
        }else{
            // 取消关注
            userFollowRecordMapper.deleteById(record.getId());

            // 被关注者 粉丝数 -1
            usersMapper.decreaseFansCount(followeeId);

            // 关注者 关注数 -1
            usersMapper.decreaseFollowCount(userId);

            isFollow = false;
        }

        UserFollowRecordVO vo = new UserFollowRecordVO();
        vo.setIsFollow(isFollow);
        vo.setFansCount(usersMapper.selectById(followeeId).getFansCount());
        vo.setFollowCount(usersMapper.selectById(userId).getFollowCount());

        return R.ok("success",vo);
    }

    @Override
    public R getUserFollowRecord(Long followerId, Long followeeId) {

        UserFollowRecord userFollowRecord = userFollowRecordMapper.selectOne(new QueryWrapper<UserFollowRecord>()
                .eq("follower_id", followerId)
                .eq("followee_id", followeeId));
        if (userFollowRecord != null) {
            return R.ok("success",userFollowRecord);
        }

        return R.error("fail");
    }
}
