package com.example.learningcheckin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.learningcheckin.common.Result;
import com.example.learningcheckin.entity.SysNotice;
import com.example.learningcheckin.mapper.SysNoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    @Autowired
    private SysNoticeMapper sysNoticeMapper;

    /**
     * 获取最新的公告列表（供学生和教师查看）
     */
    @GetMapping("/public")
    public Result<List<SysNotice>> getPublicAnnouncements(@RequestParam(defaultValue = "5") Integer limit) {
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysNotice::getType, "ANNOUNCEMENT")
               .orderByDesc(SysNotice::getCreateTime)
               .last("LIMIT " + limit);
        List<SysNotice> notices = sysNoticeMapper.selectList(wrapper);
        return Result.success(notices);
    }
}
