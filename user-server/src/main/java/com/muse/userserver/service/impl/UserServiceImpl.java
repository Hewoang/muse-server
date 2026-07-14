package com.muse.userserver.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.domain.*;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.dto.UserInfo;
import com.muse.commoncore.utils.AuthUtils;
import com.muse.userserver.domain.AddUserRequest;
import com.muse.userserver.domain.RegisterRequest;
import com.muse.userserver.domain.UpdateUserRequest;
import com.muse.userserver.dto.UserDTO;
import com.muse.userserver.mapper.MenuMapper;
import com.muse.userserver.mapper.RolesMapper;
import com.muse.userserver.mapper.UserMapper;
import com.muse.userserver.mapper.UserRolesMapper;
import com.muse.userserver.service.EmailService;
import com.muse.userserver.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private RolesMapper rolesMapper;
    @Resource
    private MenuMapper menuMapper;
    @Resource
    private UserRolesMapper userRolesMapper;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    private EmailService emailService;

    private static final String REG_CODE_PREFIX = "REG_CODE";
    private static final String PWD_CODE_PREFIX = "PWD_CODE";
    private static final String RESET_CODE_PREFIX = "RESET_CODE";

    @Override
    public Result getUserInfo() {

        LoginUser loginUser = AuthUtils.getLoginUser();

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUserId, loginUser.getUserid()));

        List<Menu> menus = transformTree(menuMapper.selectMenuByUserId(user.getUserId()));

        String role = loginUser.getRole();

        UserInfo build = UserInfo.builder()
                .user(user)
                .role(role)
                .menus(menus)
                .build();
        return Result.success(build);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateUserInfo(UpdateUserRequest updateUserRequest) {
        if (updateUserRequest == null || updateUserRequest.getUserId() == null) {
            return Result.error("用户ID不能为空");
        }

        Long userId = updateUserRequest.getUserId();
        
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            return Result.error("用户不存在");
        }

        try {
            // 更新用户名（检查唯一性）
            if (updateUserRequest.getUsername() != null && !updateUserRequest.getUsername().isEmpty()) {
                User usernameExist = userMapper.selectOne(new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, updateUserRequest.getUsername())
                        .ne(User::getUserId, userId));
                if (usernameExist != null) {
                    return Result.error("用户名已存在");
                }
                existUser.setUsername(updateUserRequest.getUsername());
            }

            // 更新邮箱（检查唯一性）
            if (updateUserRequest.getEmail() != null && !updateUserRequest.getEmail().isEmpty()) {
                User emailExist = userMapper.selectOne(new LambdaQueryWrapper<User>()
                        .eq(User::getEmail, updateUserRequest.getEmail())
                        .ne(User::getUserId, userId));
                if (emailExist != null) {
                    return Result.error("邮箱已存在");
                }
                existUser.setEmail(updateUserRequest.getEmail());
            }

            // 更新昵称
            if (updateUserRequest.getMonicker() != null) {
                existUser.setMonicker(updateUserRequest.getMonicker());
            }

            // 更新头像
            if (updateUserRequest.getAvatar() != null) {
                existUser.setAvatar(updateUserRequest.getAvatar());
            }

            // 更新状态
            if (updateUserRequest.getStatus() != null) {
                existUser.setStatus(updateUserRequest.getStatus());
            }

            // 更新密码（需要加密）
            if (updateUserRequest.getPassword() != null && !updateUserRequest.getPassword().isEmpty()) {
                existUser.setPassword(passwordEncoder.encode(updateUserRequest.getPassword()));
            }

            // 执行用户信息更新
            int updated = userMapper.updateById(existUser);
            if (updated <= 0) {
                return Result.error("用户信息更新失败");
            }

            // 如果提供了角色ID，更新用户角色关联
            if (updateUserRequest.getRole() != null) {
                // 先删除旧的角色关联
                userRolesMapper.delete(new LambdaQueryWrapper<UserRoles>().eq(UserRoles::getUserId, userId));
                
                // 插入新的角色关联
                UserRoles userRoles = UserRoles.builder()
                        .userId(userId)
                        .roleId(updateUserRequest.getRole())
                        .build();
                
                if (userRolesMapper.insert(userRoles) <= 0) {
                    return Result.error("用户角色更新失败");
                }
            }

            return Result.success("用户信息更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("用户信息更新失败：" + e.getMessage());
        }
    }

    @Override
    public Result getAllUser() {
        return null;
    }

    @Override
    public Result getAllUserPage(Integer pageNum, Integer pageSize, String username) {
        // 设置默认值
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        Page<UserDTO> page = new Page<>(pageNum, pageSize);

        IPage<UserDTO> userPage = userMapper.selectUserAndRolePage(page, username);
        return Result.success(userPage);
    }


    @Override
    public Result insertUser(AddUserRequest addUserRequest) {

        if (userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, addUserRequest.getUsername())) != null){
            return Result.error("用户已存在");
        }
        if (userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, addUserRequest.getEmail())) != null) {
            return Result.error("邮箱已存在");
        }

        User user = User.builder()
                .username(addUserRequest.getUsername())
                .password(passwordEncoder.encode(addUserRequest.getPassword()))
                .email(addUserRequest.getEmail())
                .status(0)
                .build();
        if (userMapper.insert(user) <= 0) {
            return Result.error("用户插入失败");
        }

        Long userId = user.getUserId();
        UserRoles userRoles = UserRoles.builder()
                .userId(userId)
                .roleId(addUserRequest.getRole())
                .build();

        if (userRolesMapper.insert(userRoles) <= 0){
            return Result.error("角色关联插入失败");
        }
        return Result.success("用户插入成功");
    }

    @Override
    public Result deleteUser(Long userId) {
        // 先删除用户角色关联
        userRolesMapper.delete(new LambdaQueryWrapper<UserRoles>().eq(UserRoles::getUserId, userId));
        // 再删除用户
        if (userMapper.deleteById(userId) <= 0) {
            return Result.error("用户删除失败");
        }
        return Result.success("用户删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteUsers(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Result.error("请选择要删除的用户");
        }

        try {
            // 先批量删除用户角色关联
            int roleDeleted = userRolesMapper.delete(
                    new LambdaQueryWrapper<UserRoles>().in(UserRoles::getUserId, userIds)
            );

            // 再批量删除用户
            int userDeleted = userMapper.deleteBatchIds(userIds);
            
            if (userDeleted == 0) {
                return Result.error("未找到要删除的用户，可能用户已被删除或ID不存在");
            }
            
            if (userDeleted < userIds.size()) {
                return Result.success("部分删除成功：成功删除 " + userDeleted + " 个用户，" 
                    + roleDeleted + " 条关联记录，" 
                    + (userIds.size() - userDeleted) + " 个用户不存在");
            }
            
            return Result.success("成功删除 " + userDeleted + " 个用户，" + roleDeleted + " 条关联记录");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("用户批量删除失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result register(RegisterRequest registerRequest) {
        if (registerRequest.getCode() == null || registerRequest.getCode().isEmpty()) {
            return Result.error("验证码不能为空");
        }

        String savedCode = emailService.getCode(registerRequest.getEmail(), REG_CODE_PREFIX);
        if (savedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }
        if (!savedCode.equals(registerRequest.getCode())) {
            return Result.error("验证码不正确");
        }

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, registerRequest.getUsername()));
        if (user != null){
            return Result.error("用户已存在");
        }

        if (userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, registerRequest.getEmail())) != null) {
            return Result.error("邮箱已存在");
        }

        User newUser = User.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .email(registerRequest.getEmail())
                .status(0)
                .build();

        if (userMapper.insert(newUser) <= 0) {
            return Result.error("用户插入失败");
        }

        Long userId = newUser.getUserId();

        UserRoles userRoles = UserRoles.builder()
                .userId(userId)
                .roleId(1)
                .build();

        if (userRolesMapper.insert(userRoles) <= 0){
            return Result.error("角色关联插入失败");
        }

        emailService.deleteCode(registerRequest.getEmail(), REG_CODE_PREFIX);
        return Result.success("注册成功");
    }

    @Override
    public Result sendRegCode(String email) {
        if (email == null || email.isEmpty()) {
            return Result.error("邮箱不能为空");
        }

        User exist = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (exist != null) {
            return Result.error("该邮箱已被注册");
        }

        String code = RandomUtil.randomNumbers(6);
        emailService.saveCode(email, code, REG_CODE_PREFIX);
        emailService.sendVerificationCode(email, code, "注册验证");
        return Result.success("验证码已发送");
    }

    @Override
    public Result sendPwdCode(String email) {
        if (email == null || email.isEmpty()) {
            return Result.error("邮箱不能为空");
        }

        LoginUser loginUser = AuthUtils.getLoginUser();
        User currentUser = userMapper.selectById(loginUser.getUserid());
        if (currentUser == null || !email.equals(currentUser.getEmail())) {
            return Result.error("邮箱与当前用户不匹配");
        }

        String code = RandomUtil.randomNumbers(6);
        emailService.saveCode(email, code, PWD_CODE_PREFIX);
        emailService.sendVerificationCode(email, code, "修改密码验证");
        return Result.success("验证码已发送");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result changePassword(String email, String code, String newPassword) {
        if (email == null || email.isEmpty()) {
            return Result.error("邮箱不能为空");
        }
        if (code == null || code.isEmpty()) {
            return Result.error("验证码不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error("新密码不能为空");
        }

        LoginUser loginUser = AuthUtils.getLoginUser();
        User currentUser = userMapper.selectById(loginUser.getUserid());
        if (currentUser == null || !email.equals(currentUser.getEmail())) {
            return Result.error("邮箱与当前用户不匹配");
        }

        String savedCode = emailService.getCode(email, PWD_CODE_PREFIX);
        if (savedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }
        if (!savedCode.equals(code)) {
            return Result.error("验证码不正确");
        }

        currentUser.setPassword(passwordEncoder.encode(newPassword));
        if (userMapper.updateById(currentUser) <= 0) {
            return Result.error("密码修改失败");
        }

        emailService.deleteCode(email, PWD_CODE_PREFIX);
        return Result.success("密码修改成功");
    }

    @Override
    public Result changePasswordWithOld(String oldPassword, String newPassword) {
        if (oldPassword == null || oldPassword.isEmpty()) {
            return Result.error("原密码不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error("新密码不能为空");
        }

        LoginUser loginUser = AuthUtils.getLoginUser();
        User user = userMapper.selectById(loginUser.getUserid());
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码不正确");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        if (userMapper.updateById(user) <= 0) {
            return Result.error("密码修改失败");
        }
        return Result.success("密码修改成功");
    }

    @Override
    public Result sendResetCode(String email) {
        if (email == null || email.isEmpty()) {
            return Result.error("邮箱不能为空");
        }

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (user == null) {
            return Result.error("该邮箱未注册");
        }

        String code = RandomUtil.randomNumbers(6);
        emailService.saveCode(email, code, RESET_CODE_PREFIX);
        emailService.sendVerificationCode(email, code, "重置密码验证");
        return Result.success("验证码已发送");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result resetPassword(String email, String code, String newPassword) {
        if (email == null || email.isEmpty()) {
            return Result.error("邮箱不能为空");
        }
        if (code == null || code.isEmpty()) {
            return Result.error("验证码不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error("新密码不能为空");
        }

        String savedCode = emailService.getCode(email, RESET_CODE_PREFIX);
        if (savedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }
        if (!savedCode.equals(code)) {
            return Result.error("验证码不正确");
        }

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        if (userMapper.updateById(user) <= 0) {
            return Result.error("密码重置失败");
        }

        emailService.deleteCode(email, RESET_CODE_PREFIX);
        return Result.success("密码重置成功");
    }

    /**
     * 递归处理菜单 数组转换成树形结构
     * @param menus
     * @return
     */
    private List<Menu> transformTree(List<Menu>  menus) {

        List<Menu> collect = menus.stream().filter(menu -> menu.getParentId() == 0).toList();

        collect.forEach(menu -> {
            List<Menu> child = menus.stream().filter(m -> m.getParentId().equals(menu.getMenuId())).toList();
            menu.setChildren(child);
        });

        return collect;
    }
}
