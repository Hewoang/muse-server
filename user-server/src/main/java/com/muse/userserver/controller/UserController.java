package com.muse.userserver.controller;

import com.muse.commonbase.domain.User;
import com.muse.commonbase.result.Result;
import com.muse.userserver.domain.AddUserRequest;
import com.muse.userserver.domain.ChangePasswordRequest;
import com.muse.userserver.domain.RegisterRequest;
import com.muse.userserver.domain.ResetPasswordRequest;
import com.muse.userserver.domain.UpdateUserRequest;
import com.muse.userserver.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @GetMapping("/userInfo")
    public Result getUserInfo() {
        return userService.getUserInfo();
    }


    @PostMapping("/updateUser")
    public Result updateUserInfo(@RequestBody UpdateUserRequest updateUserRequest) {
        System.out.println(updateUserRequest.getUserId()+"----"+ updateUserRequest.getUsername()+"----"+ updateUserRequest.getEmail()+"----"+ updateUserRequest.getStatus()+"----"+ updateUserRequest.getRole());
        return userService.updateUserInfo(updateUserRequest);
    }

    @GetMapping("/getUsersPage")
    public Result getUsersPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username) {
        return userService.getAllUserPage(pageNum, pageSize, username);
    }

    @PostMapping("/addUser")
    public Result addUser(@RequestBody AddUserRequest addUserRequest) {
        return userService.insertUser(addUserRequest);
    }

    @DeleteMapping ("/deleteUser")
    public Result deleteUser(@RequestParam("userid") Long userid) {
        return userService.deleteUser(userid);
    }

    @PostMapping("/batchDeleteUsers")
    public Result batchDeleteUsers(@RequestBody List<Long> userIds) {
        System.out.println("userIds = " + userIds);
        return userService.batchDeleteUsers(userIds);
    }

    @PostMapping("/register")
    public Result register(@RequestBody RegisterRequest registerRequest) {
        return userService.register(registerRequest);
    }

    @PostMapping("/sendRegCode")
    public Result sendRegCode(@RequestParam String email) {
        return userService.sendRegCode(email);
    }

    @PostMapping("/sendPwdCode")
    public Result sendPwdCode(@RequestParam String email) {
        return userService.sendPwdCode(email);
    }

    @PostMapping("/changePassword")
    public Result changePassword(@RequestBody ChangePasswordRequest request) {
        return userService.changePassword(request.getEmail(), request.getCode(), request.getNewPassword());
    }

    @PostMapping("/changePasswordWithOld")
    public Result changePasswordWithOld(@RequestBody java.util.Map<String, String> request) {
        return userService.changePasswordWithOld(request.get("oldPassword"), request.get("newPassword"));
    }

    @PostMapping("/sendResetCode")
    public Result sendResetCode(@RequestParam String email) {
        return userService.sendResetCode(email);
    }

    @PostMapping("/resetPassword")
    public Result resetPassword(@RequestBody ResetPasswordRequest request) {
        return userService.resetPassword(request.getEmail(), request.getCode(), request.getNewPassword());
    }

}
