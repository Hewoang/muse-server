package com.muse.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.commonbase.domain.UserRoles;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRolesMapper extends BaseMapper<UserRoles> {
}
