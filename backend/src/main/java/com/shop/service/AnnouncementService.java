package com.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.entity.Announcement;
import com.shop.mapper.AnnouncementMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AnnouncementService {
    private final AnnouncementMapper announcementMapper;
    
    public AnnouncementService(AnnouncementMapper announcementMapper) {
        this.announcementMapper = announcementMapper;
    }
    
    public List<Announcement> list() {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1).orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectList(wrapper);
    }
    
    public List<Announcement> listAll() {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectList(wrapper);
    }
    
    public boolean add(Announcement announcement) {
        announcement.setDeleted(0);
        return announcementMapper.insert(announcement) > 0;
    }
    
    public boolean delete(Long id) {
        return announcementMapper.deleteById(id) > 0;
    }
    
    public boolean updateById(Announcement announcement) {
        return announcementMapper.updateById(announcement) > 0;
    }
}
