package com.xiaou.studyroom.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaou.studyroom.entity.Announcement;
import com.xiaou.studyroom.mapper.AnnouncementMapper;
import com.xiaou.studyroom.service.AnnouncementService;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {
    @Override
    public Page<Announcement> getAnnouncementPage(int current, int size, String keyword) {
        Page<Announcement> page = new Page<>(current, size);
        return baseMapper.selectPage(page, null);
    }

    @Override
    public Announcement getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public boolean save(Announcement announcement) {
        return baseMapper.insert(announcement) > 0;
    }

    @Override
    public boolean updateById(Announcement announcement) {
        return baseMapper.updateById(announcement) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public Announcement getLatestAnnouncement() {
        return baseMapper.selectList(null).stream()
                .filter(a -> a.getStatus() == 1)
                .max((a1, a2) -> a1.getCreateTime().compareTo(a2.getCreateTime()))
                .orElse(null);
    }
}
