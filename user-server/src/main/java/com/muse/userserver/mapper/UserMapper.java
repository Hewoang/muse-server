package com.muse.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.domain.User;
import com.muse.userserver.dto.UserDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    List<UserDTO> selectUserAndRole();

    IPage<UserDTO> selectUserAndRolePage(Page<UserDTO> page, @Param("keyword") String keyword);
}
