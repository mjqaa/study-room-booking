package com.xiaou.studyroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.entity.StudyGroup;

import java.util.List;

public interface StudyGroupService {
    boolean createGroup(StudyGroup group, Long userId);
    boolean updateGroup(StudyGroup group);
    boolean deleteGroup(Long groupId);
    StudyGroup getGroupById(Long groupId);
    Page<StudyGroup> getGroupPage(int current, int size, String keyword);
    List<StudyGroup> getGroupsByUserId(Long userId);
    boolean joinGroup(Long groupId, Long userId);
    boolean leaveGroup(Long groupId, Long userId);
    List<Long> getGroupMemberIds(Long groupId);
}