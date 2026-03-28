package com.shop.controller;

import com.shop.common.Result;
import com.shop.entity.Announcement;
import com.shop.service.AnnouncementService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {
    private final AnnouncementService announcementService;
    
    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }
    
    @GetMapping("/list")
    public Result<List<Announcement>> list() {
        return Result.success(announcementService.list());
    }
    
    @GetMapping("/all")
    public Result<List<Announcement>> listAll() {
        return Result.success(announcementService.listAll());
    }
    
    @PostMapping
    public Result<Void> add(@RequestBody Announcement announcement) {
        if (announcementService.add(announcement)) {
            return Result.success();
        }
        return Result.error("发布公告失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (announcementService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除公告失败");
    }
    
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Announcement announcement) {
        announcement.setId(id);
        if (announcementService.updateById(announcement)) {
            return Result.success();
        }
        return Result.error("更新公告失败");
    }
}
