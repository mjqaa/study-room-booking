package com.xiaou.studyroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.common.Result;
import com.xiaou.studyroom.entity.Announcement;
import com.xiaou.studyroom.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/announcement")
@CrossOrigin
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @PostMapping
    public Result<String> save(@RequestBody Announcement announcement) {
        if (announcementService.save(announcement)) {
            return Result.success("保存成功");
        } else {
            return Result.error("保存失败");
        }
    }

    @PutMapping
    public Result<String> update(@RequestBody Announcement announcement) {
        if (announcementService.updateById(announcement)) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public Result<String> remove(@PathVariable Long id) {
        if (announcementService.removeById(id)) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        if (announcement != null) {
            return Result.success(announcement);
        } else {
            return Result.error("公告不存在");
        }
    }

    @GetMapping("/page")
    public Result<Page<Announcement>> getPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<Announcement> page = announcementService.getAnnouncementPage(current, size, keyword);
        return Result.success(page);
    }

    @GetMapping("/latest")
    public Result<Announcement> getLatest() {
        Announcement announcement = announcementService.getLatestAnnouncement();
        if (announcement != null) {
            return Result.success(announcement);
        } else {
            return Result.success(null);
        }
    }
}
