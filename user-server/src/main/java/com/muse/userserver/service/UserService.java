package com.muse.userserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.muse.commonbase.domain.User;
import com.muse.commonbase.result.Result;
import com.muse.userserver.domain.AddUserRequest;
import com.muse.userserver.domain.RegisterRequest;
import com.muse.userserver.domain.UpdateUserRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {

    Result getUserInfo();

    Result updateUserInfo(UpdateUserRequest updateUserRequest);

    Result getAllUser();

    Result insertUser(AddUserRequest addUserRequest);

    Result deleteUser(Long userId);

    Result batchDeleteUsers(List<Long> userIds);

    Result register(RegisterRequest registerRequest);

    Result getAllUserPage(Integer pageNum, Integer pageSize, String username);

    Result sendRegCode(String email);

    Result sendPwdCode(String email);

    Result changePassword(String email, String code, String newPassword);

    Result changePasswordWithOld(String oldPassword, String newPassword);

    Result sendResetCode(String email);

    Result resetPassword(String email, String code, String newPassword);
}
