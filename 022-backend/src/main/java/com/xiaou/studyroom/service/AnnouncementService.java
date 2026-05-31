package com.xiaou.studyroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaou.studyroom.entity.Announcement;

public interface AnnouncementService {
    Page<Announcement> getAnnouncementPage(int current, int size, String keyword);
    Announcement getById(Long id);
    boolean save(Announcement announcement);
    boolean updateById(Announcement announcement);
    boolean removeById(Long id);
    Announcement getLatestAnnouncement();
}
