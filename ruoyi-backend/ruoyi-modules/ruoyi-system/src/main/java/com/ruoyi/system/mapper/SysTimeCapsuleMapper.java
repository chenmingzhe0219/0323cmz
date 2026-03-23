package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysTimeCapsule;

/**
 * 时光胶囊 Mapper接口
 */
public interface SysTimeCapsuleMapper {
    /** 查询胶囊详情 */
    public SysTimeCapsule selectCapsuleById(Long capsuleId);

    /** 查询胶囊列表 */
    public List<SysTimeCapsule> selectCapsuleList(SysTimeCapsule capsule);

    /** 新增胶囊 */
    public int insertCapsule(SysTimeCapsule capsule);

    public int updateCapsule(SysTimeCapsule capsule);
    /**
     * 删除时光胶囊
     * @param capsuleId 胶囊ID
     * @return 结果
     */
    public int deleteCapsuleById(Long capsuleId);
}