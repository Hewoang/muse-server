package com.muse.authserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.commonbase.domain.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Set;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    List<String> selectPermsById(Long userId);

    String selectRoleById(Long userid);

    Integer selectRoleIdByName(String roleName);

}
