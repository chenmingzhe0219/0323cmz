package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.SysTimeCapsuleMapper;
import com.ruoyi.system.domain.SysTimeCapsule;
import com.ruoyi.system.service.ISysTimeCapsuleService;

@Service
public class SysTimeCapsuleServiceImpl implements ISysTimeCapsuleService {

    @Autowired
    private SysTimeCapsuleMapper capsuleMapper;

    @Override
    public SysTimeCapsule selectCapsuleById(Long capsuleId) {
        // 1. 从数据库查出原始数据
        SysTimeCapsule capsule = capsuleMapper.selectCapsuleById(capsuleId);

        if (capsule == null) return null;

        // 2. 检查状态：如果已经是销毁状态，直接返回空内容
        if ("2".equals(capsule.getStatus())) {
            capsule.setContent("🔥 哎呀！这个胶囊已经由于阅后即焚逻辑化为灰烬了...");
            return capsule;
        }

        // 3. 检查时间：如果还没到解封时间
        Date now = new Date();
        if (now.before(capsule.getOpenTime())) {
            capsule.setContent("🔒 还没到时间，别想通过详情接口偷看内容哦！");
            return capsule;
        }

        // 4. 【核心】阅后即焚逻辑
        if ("1".equals(capsule.getIsBurn())) {
            // 如果是阅后即焚，我们在这里直接修改数据库状态为 2 (已销毁)
            SysTimeCapsule updateVo = new SysTimeCapsule();
            updateVo.setCapsuleId(capsuleId);
            updateVo.setStatus("2"); // 标记为已销毁

            // 执行更新操作
            capsuleMapper.updateCapsule(updateVo);

            // 备注：虽然数据库变了，但当前这次查询拿到的 capsule 对象里还有内容，可以正常返回给用户看最后一眼
            capsule.setRemark("注意：阅后即焚已触发，此内容是最后一次展示。");
        }

        return capsule;
    }

    @Override
    public List<SysTimeCapsule> selectCapsuleList(SysTimeCapsule capsule) {
        // 列表页通常不展示完整内容，或者强制清空内容防止抓包
        List<SysTimeCapsule> list = capsuleMapper.selectCapsuleList(capsule);
        for (SysTimeCapsule item : list) {
            item.setContent("内容已折叠，请查看详情");
        }
        return list;
    }

    @Override
    public int insertCapsule(SysTimeCapsule capsule) {
        // 默认状态为 0 (待解封)
        capsule.setStatus("0");
        return capsuleMapper.insertCapsule(capsule);
    }

    @Override
    public int deleteCapsuleById(Long capsuleId) {
        return capsuleMapper.deleteCapsuleById(capsuleId);
    }
}