package com.xiaou.studyroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.common.Result;
import com.xiaou.studyroom.entity.StudyGroup;
import com.xiaou.studyroom.service.StudyGroupService;
import com.xiaou.studyroom.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/group")
@CrossOrigin
public class StudyGroupController {

    @Autowired
    private StudyGroupService studyGroupService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/create")
    public Result<String> createGroup(@RequestHeader("Authorization") String token, @RequestBody StudyGroup group) {
        try {
            String actualToken = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(actualToken);
            group.setCreatedBy(userId);
            group.setStatus(1);
            group.setDeleted(0);
            if (studyGroupService.createGroup(group, userId)) {
                return Result.success("创建学习小组成功");
            } else {
                return Result.error("创建学习小组失败");
            }
        } catch (Exception e) {
            return Result.error("创建学习小组失败: " + e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<String> updateGroup(@RequestBody StudyGroup group) {
        if (studyGroupService.updateGroup(group)) {
            return Result.success("更新学习小组成功");
        } else {
            return Result.error("更新学习小组失败");
        }
    }

    @DeleteMapping("/{groupId}")
    public Result<String> deleteGroup(@PathVariable Long groupId) {
        if (studyGroupService.deleteGroup(groupId)) {
            return Result.success("删除学习小组成功");
        } else {
            return Result.error("删除学习小组失败");
        }
    }

    @GetMapping("/{groupId}")
    public Result<StudyGroup> getGroupById(@PathVariable Long groupId) {
        StudyGroup group = studyGroupService.getGroupById(groupId);
        if (group != null) {
            return Result.success(group);
        } else {
            return Result.error("学习小组不存在");
        }
    }

    @GetMapping("/page")
    public Result<Page<StudyGroup>> getGroupPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<StudyGroup> page = studyGroupService.getGroupPage(current, size, keyword);
        return Result.success(page);
    }

    @GetMapping("/my")
    public Result<List<StudyGroup>> getMyGroups(@RequestHeader("Authorization") String token) {
        try {
            String actualToken = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(actualToken);
            List<StudyGroup> groups = studyGroupService.getGroupsByUserId(userId);
            return Result.success(groups);
        } catch (Exception e) {
            return Result.error("获取我的学习小组失败: " + e.getMessage());
        }
    }

    @PostMapping("/{groupId}/join")
    public Result<String> joinGroup(@RequestHeader("Authorization") String token, @PathVariable Long groupId) {
        try {
            String actualToken = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(actualToken);
            if (studyGroupService.joinGroup(groupId, userId)) {
                return Result.success("加入学习小组成功");
            } else {
                return Result.error("加入学习小组失败，可能已经是成员");
            }
        } catch (Exception e) {
            return Result.error("加入学习小组失败: " + e.getMessage());
        }
    }

    @PostMapping("/{groupId}/leave")
    public Result<String> leaveGroup(@RequestHeader("Authorization") String token, @PathVariable Long groupId) {
        try {
            String actualToken = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(actualToken);
            if (studyGroupService.leaveGroup(groupId, userId)) {
                return Result.success("退出学习小组成功");
            } else {
                return Result.error("退出学习小组失败");
            }
        } catch (Exception e) {
            return Result.error("退出学习小组失败: " + e.getMessage());
        }
    }

    @GetMapping("/{groupId}/members")
    public Result<List<Long>> getGroupMembers(@PathVariable Long groupId) {
        List<Long> memberIds = studyGroupService.getGroupMemberIds(groupId);
        return Result.success(memberIds);
    }
}