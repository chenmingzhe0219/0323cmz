package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysTimeCapsule;

public interface ISysTimeCapsuleService {
    public SysTimeCapsule selectCapsuleById(Long capsuleId);
    public List<SysTimeCapsule> selectCapsuleList(SysTimeCapsule capsule);
    public int insertCapsule(SysTimeCapsule capsule);
    public int deleteCapsuleById(Long capsuleId);
}