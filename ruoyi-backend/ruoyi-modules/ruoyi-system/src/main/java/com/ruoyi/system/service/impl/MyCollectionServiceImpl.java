package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.MyCollectionMapper;
import com.ruoyi.system.domain.MyCollection;
import com.ruoyi.system.service.IMyCollectionService;
import com.baomidou.mybatisplus.core.metadata.IPage;

@Service
public class MyCollectionServiceImpl implements IMyCollectionService {
    @Autowired
    private MyCollectionMapper myCollectionMapper;

    @Override
    public MyCollection selectCollectionById(Long id) {
        return myCollectionMapper.selectCollectionById(id);
    }

    @Override
    public List<MyCollection> selectCollectionList(IPage<MyCollection> page, MyCollection myCollection) {
        // 将 page 传给 mapper
        return myCollectionMapper.selectCollectionList(page, myCollection);
    }

    @Override
    public int insertCollection(MyCollection myCollection) {
        myCollection.setCreateTime(new Date());
        return myCollectionMapper.insertCollection(myCollection);
    }

    @Override
    public int updateCollection(MyCollection myCollection) {
        myCollection.setUpdateTime(new Date());
        return myCollectionMapper.updateCollection(myCollection);
    }

    @Override
    public int deleteCollectionByIds(Long[] ids) {
        return myCollectionMapper.deleteCollectionByIds(ids);
    }

    @Override
    public int deleteCollectionById(Long id) {
        return myCollectionMapper.deleteCollectionById(id);
    }
}