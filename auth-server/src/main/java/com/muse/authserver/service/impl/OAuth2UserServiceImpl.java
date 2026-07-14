package com.muse.authserver.service.impl;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.muse.commonbase.domain.OauthAccount;
import com.muse.commonbase.domain.User;
import com.muse.commonbase.domain.UserRoles;
import com.muse.authserver.mapper.OauthAccountMapper;
import com.muse.authserver.mapper.UserMapper;
import com.muse.authserver.mapper.UserRolesMapper;
import jakarta.annotation.Resource;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class OAuth2UserServiceImpl extends DefaultOAuth2UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private OauthAccountMapper oauthAccountMapper;

    @Resource
    private UserRolesMapper userRolesMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        String provider = userRequest.getClientRegistration().getRegistrationId();
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String userNameAttributeName = userRequest.getClientRegistration()
                .getProviderDetails().getUserInfoEndpoint()
                .getUserNameAttributeName();
        String providerUserId = oAuth2User.getAttribute(userNameAttributeName).toString();

        OauthAccount account = oauthAccountMapper.selectOne(
                new LambdaQueryWrapper<OauthAccount>()
                        .eq(OauthAccount::getProvider, provider)
                        .eq(OauthAccount::getProviderUserId, providerUserId));

        Long localUserId;
        String localUsername;

        if (account != null) {
            User user = userMapper.selectById(account.getUserId());
            if (user == null) {
                throw new UsernameNotFoundException("关联的本地用户不存在");
            }
            if (user.getStatus() != null && user.getStatus() != 0) {
                throw new UsernameNotFoundException("该账号已被禁用");
            }
            localUserId = user.getUserId();
            localUsername = user.getUsername();
        } else {
//            Integer userRoleId = userMapper.selectRoleIdByName("user");
//            if (userRoleId == null) {
//                throw new RuntimeException("默认角色未配置");
//            }

            User newUser = User.builder()
                    .username(provider + "_" + providerUserId)
                    .monicker(oAuth2User.getAttribute("name"))
                    .email(oAuth2User.getAttribute("email"))
                    .avatar(oAuth2User.getAttribute("avatar_url"))
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .status(0)
                    .build();
            userMapper.insert(newUser);
            localUserId = newUser.getUserId();
            localUsername = newUser.getUsername();

            userRolesMapper.insert(UserRoles.builder()
                    .userId(localUserId)
                    .roleId(1) // 默认角色为user，角色ID为1
                    .build());

            oauthAccountMapper.insert(OauthAccount.builder()
                    .userId(localUserId)
                    .provider(provider)
                    .providerUserId(providerUserId)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build());
        }

        Map<String, Object> attrs = new HashMap<>(oAuth2User.getAttributes());
        attrs.put("localUserId", localUserId);
        attrs.put("localUsername", localUsername);

        return new DefaultOAuth2User(
                Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
                attrs,
                userRequest.getClientRegistration().getProviderDetails()
                        .getUserInfoEndpoint().getUserNameAttributeName());
    }
}
