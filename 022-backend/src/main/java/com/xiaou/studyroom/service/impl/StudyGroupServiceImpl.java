package com.xiaou.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.entity.GroupMember;
import com.xiaou.studyroom.entity.StudyGroup;
import com.xiaou.studyroom.mapper.GroupMemberMapper;
import com.xiaou.studyroom.mapper.StudyGroupMapper;
import com.xiaou.studyroom.service.StudyGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudyGroupServiceImpl implements StudyGroupService {

    @Autowired
    private StudyGroupMapper studyGroupMapper;

    @Autowired
    private GroupMemberMapper groupMemberMapper;

    @Override
    @Transactional
    public boolean createGroup(StudyGroup group, Long userId) {
        // 创建学习小组
        if (studyGroupMapper.insert(group) > 0) {
            // 添加创建者为小组成员，角色为管理员（1）
            GroupMember member = new GroupMember();
            member.setGroupId(group.getId());
            member.setUserId(userId);
            member.setRole(1); // 1: 管理员
            member.setStatus(1);
            member.setDeleted(0);
            return groupMemberMapper.insert(member) > 0;
        }
        return false;
    }

    @Override
    public boolean updateGroup(StudyGroup group) {
        return studyGroupMapper.updateById(group) > 0;
    }

    @Override
    @Transactional
    public boolean deleteGroup(Long groupId) {
        // 先删除小组成员
        QueryWrapper<GroupMember> memberWrapper = new QueryWrapper<>();
        memberWrapper.eq("group_id", groupId);
        groupMemberMapper.delete(memberWrapper);
        // 再删除学习小组
        return studyGroupMapper.deleteById(groupId) > 0;
    }

    @Override
    public StudyGroup getGroupById(Long groupId) {
        return studyGroupMapper.selectById(groupId);
    }

    @Override
    public Page<StudyGroup> getGroupPage(int current, int size, String keyword) {
        Page<StudyGroup> page = new Page<>(current, size);
        QueryWrapper<StudyGroup> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("group_name", keyword);
        }
        wrapper.eq("deleted", 0);
        return studyGroupMapper.selectPage(page, wrapper);
    }

    @Override
    public List<StudyGroup> getGroupsByUserId(Long userId) {
        // 查询用户所在的所有小组
        QueryWrapper<GroupMember> memberWrapper = new QueryWrapper<>();
        memberWrapper.eq("user_id", userId);
        memberWrapper.eq("status", 1);
        memberWrapper.eq("deleted", 0);
        List<GroupMember> members = groupMemberMapper.selectList(memberWrapper);

        // 根据小组ID查询小组信息
        return members.stream()
                .map(member -> studyGroupMapper.selectById(member.getGroupId()))
                .filter(group -> group != null && group.getDeleted() == 0)
                .collect(Collectors.toList());
    }

    @Override
    public boolean joinGroup(Long groupId, Long userId) {
        // 检查是否已经是小组成员
        QueryWrapper<GroupMember> wrapper = new QueryWrapper<>();
        wrapper.eq("group_id", groupId);
        wrapper.eq("user_id", userId);
        if (groupMemberMapper.selectOne(wrapper) != null) {
            return false; // 已经是成员
        }

        // 添加为新成员，角色为普通成员（2）
        GroupMember member = new GroupMember();
        member.setGroupId(groupId);
        member.setUserId(userId);
        member.setRole(2); // 2: 普通成员
        member.setStatus(1);
        member.setDeleted(0);
        return groupMemberMapper.insert(member) > 0;
    }

    @Override
    public boolean leaveGroup(Long groupId, Long userId) {
        QueryWrapper<GroupMember> wrapper = new QueryWrapper<>();
        wrapper.eq("group_id", groupId);
        wrapper.eq("user_id", userId);
        return groupMemberMapper.delete(wrapper) > 0;
    }

    @Override
    public List<Long> getGroupMemberIds(Long groupId) {
        QueryWrapper<GroupMember> wrapper = new QueryWrapper<>();
        wrapper.eq("group_id", groupId);
        wrapper.eq("status", 1);
        wrapper.eq("deleted", 0);
        return groupMemberMapper.selectList(wrapper)
                .stream()
                .map(GroupMember::getUserId)
                .collect(Collectors.toList());
    }
}