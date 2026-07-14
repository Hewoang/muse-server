package com.muse.authserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.muse.authserver.mapper.UserMapper;
import com.muse.commonbase.constant.MessageConstant;
import com.muse.commonbase.domain.LoginUser;
import com.muse.commonbase.domain.User;
import jakarta.annotation.Resource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Resource
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户信息
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));

        // 如果没有查询到用户就抛出异常
        if (user == null) {
            throw new UsernameNotFoundException(MessageConstant.USERNAME + MessageConstant.NOT_FOUND);
        }

        // 查询权限信息
        List<String> perms = userMapper.selectPermsById(user.getUserId());

        // 查询角色信息
        String role = userMapper.selectRoleById(user.getUserId());

        // 封装角色+权限集合
//        List<GrantedAuthority> authorities = new ArrayList<>();
//        authorities.add(new SimpleGrantedAuthority("ROLE_"+role));
//        perms.stream().map(SimpleGrantedAuthority::new).forEach(authorities::add);

        // 封装成UserDetails对象并返回
        // 返回UserDetails实现类
        return LoginUser.builder()
                .userid(user.getUserId())
                .username(user.getUsername())
                .password(user.getPassword())
                .role("ROLE_"+role)
                .perms(perms)
                .status(user.getStatus())
                .build();

    }
}
