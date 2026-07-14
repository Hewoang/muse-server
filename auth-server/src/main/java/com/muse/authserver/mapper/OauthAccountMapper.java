package com.muse.authserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.commonbase.domain.OauthAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OauthAccountMapper extends BaseMapper<OauthAccount> {
}
