package com.muse.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.commonbase.domain.Audit;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditMapper extends BaseMapper<Audit> {
}
