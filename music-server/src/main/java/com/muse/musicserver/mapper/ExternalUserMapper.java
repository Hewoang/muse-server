package com.muse.musicserver.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ExternalUserMapper {

    @Select("SELECT username FROM user WHERE userid = #{userId}")
    String selectUsernameByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM user")
    Long countAllUsers();
}
