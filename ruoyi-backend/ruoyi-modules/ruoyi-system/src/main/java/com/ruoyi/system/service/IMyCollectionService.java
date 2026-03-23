package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.MyCollection;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface IMyCollectionService {
    public MyCollection selectCollectionById(Long id);
    public List<MyCollection> selectCollectionList(IPage<MyCollection> page, MyCollection myCollection);
    public int insertCollection(MyCollection myCollection);
    public int updateCollection(MyCollection myCollection);
    public int deleteCollectionByIds(Long[] ids);
    public int deleteCollectionById(Long id);
}