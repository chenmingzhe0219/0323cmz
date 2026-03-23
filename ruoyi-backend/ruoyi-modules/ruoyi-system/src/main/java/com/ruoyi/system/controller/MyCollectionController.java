package com.ruoyi.system.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.domain.MyCollection;
import com.ruoyi.system.service.IMyCollectionService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.text.Convert;

@RestController
@RequestMapping("/collection")
public class MyCollectionController extends BaseController {
    @Autowired
    private IMyCollectionService myCollectionService;

    /** 列表查询 */
    @GetMapping("/list")
    public TableDataInfo list(MyCollection myCollection) {
        // 1. 手动从请求参数中获取 pageNum 和 pageSize
        // 如果前端没传，默认第 1 页，每页 10 条
        int pageNum = Convert.toInt(ServletUtils.getParameter("pageNum"), 1);
        int pageSize = Convert.toInt(ServletUtils.getParameter("pageSize"), 10);

        // 2. 手动创建分页对象 (这里假设你集成了 MyBatis-Plus)
        Page<MyCollection> page = new Page<>(pageNum, pageSize);

        // 3. 执行业务查询
        // 注意：如果你的 Service 返回的是普通 List，则需要在这里手动处理分页逻辑或传入 page
        List<MyCollection> list = myCollectionService.selectCollectionList(page, myCollection);

        // 4. 将 page 对象和 list 数据丢给 getDataTable
        // 满足你要求的“双参数”调用格式
        return getDataTable(page, list);
    }

    /** 详细查询 */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(myCollectionService.selectCollectionById(id));
    }

    /** 新增 */
    @PostMapping
    public AjaxResult add(@RequestBody MyCollection myCollection) {
        return toAjax(myCollectionService.insertCollection(myCollection));
    }

    /** 修改 */
    @PutMapping
    public AjaxResult edit(@RequestBody MyCollection myCollection) {
        return toAjax(myCollectionService.updateCollection(myCollection));
    }

    /** 删除 */
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(myCollectionService.deleteCollectionByIds(ids));
    }
}