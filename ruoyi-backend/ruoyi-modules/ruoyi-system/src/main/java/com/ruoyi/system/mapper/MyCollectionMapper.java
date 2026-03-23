package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.MyCollection;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

public interface MyCollectionMapper {
    /** 查询详情 */
    public MyCollection selectCollectionById(Long id);

    /** 查询列表 */
    public List<MyCollection> selectCollectionList(IPage<MyCollection> page, @Param("query") MyCollection myCollection);

    /** 新增 */
    public int insertCollection(MyCollection myCollection);

    /** 修改 */
    public int updateCollection(MyCollection myCollection);

    /** 删除 */
    public int deleteCollectionById(Long id);

    /** 批量删除 */
    public int deleteCollectionByIds(Long[] ids);
}