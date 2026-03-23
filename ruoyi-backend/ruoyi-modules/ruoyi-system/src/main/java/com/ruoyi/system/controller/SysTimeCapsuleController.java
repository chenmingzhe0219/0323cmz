package com.ruoyi.system.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.domain.SysTimeCapsule;
import com.ruoyi.system.service.ISysTimeCapsuleService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.text.Convert;

/**
 * 时光胶囊 Controller
 */
@RestController
@RequestMapping("/capsule") // 请求路径
public class SysTimeCapsuleController extends BaseController {

    @Autowired
    private ISysTimeCapsuleService capsuleService;

    /**
     * 查询时光胶囊列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysTimeCapsule capsule) {
        // 1. 手动从请求参数中获取 pageNum 和 pageSize
        // 如果前端没传，默认第 1 页，每页 10 条
        int pageNum = Convert.toInt(ServletUtils.getParameter("pageNum"), 1);
        int pageSize = Convert.toInt(ServletUtils.getParameter("pageSize"), 10);

        // 2. 手动创建 MyBatis-Plus 的 Page 对象
        Page<SysTimeCapsule> page = new Page<>(pageNum, pageSize);

        // 3. 执行业务查询（注意：此时 list 还没被分页，只是普通列表）
        List<SysTimeCapsule> list = capsuleService.selectCapsuleList(capsule);

        // 4. 将 page 和 list 丢给 getDataTable
        // 既然报错说需要这两个参数，现在我们都手动准备好了
        return getDataTable(page, list);
    }

    /**
     * 获取时光胶囊详细信息
     */
    @GetMapping(value = "/{capsuleId}")
    public AjaxResult getInfo(@PathVariable("capsuleId") Long capsuleId) {
        return success(capsuleService.selectCapsuleById(capsuleId));
    }

    /**
     * 新增时光胶囊
     */
    @PostMapping
    public AjaxResult add(@RequestBody SysTimeCapsule capsule) {
        return toAjax(capsuleService.insertCapsule(capsule));
    }

    /**
     * 删除时光胶囊
     */
    @DeleteMapping("/{capsuleId}")
    public AjaxResult remove(@PathVariable Long capsuleId) {
        return toAjax(capsuleService.deleteCapsuleById(capsuleId));
    }
}