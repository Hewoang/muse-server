package com.muse.userserver.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muse.commonbase.domain.Audit;
import com.muse.commonbase.domain.UserRoles;
import com.muse.commonbase.result.Result;
import com.muse.commoncore.utils.AuthUtils;
import com.muse.userserver.mapper.AuditMapper;
import com.muse.userserver.mapper.UserRolesMapper;
import com.muse.userserver.service.AuditService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    @Resource
    private AuditMapper auditMapper;

    @Resource
    private UserRolesMapper userRolesMapper;

    @Override
    public Result applyAudit(String reason) {
        Long userId = AuthUtils.getLoginUser().getUserid();

        LambdaQueryWrapper<Audit> queryWrapper = new LambdaQueryWrapper<Audit>()
                .eq(Audit::getUserId, userId)
                .eq(Audit::getStatus, 0);
        Audit existing = auditMapper.selectOne(queryWrapper);
        if (existing != null) {
            return Result.error("您已提交过申请，请等待审核");
        }

        Audit audit = new Audit();
        audit.setUserId(userId);
        audit.setReason(reason);
        audit.setStatus(0);
        auditMapper.insert(audit);

        return Result.success("申请已提交，请等待审核");
    }

    @Override
    public Result getAuditList(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;

        Page<Audit> page = new Page<>(pageNum, pageSize);
        IPage<Audit> resultPage = auditMapper.selectPage(page,
                new LambdaQueryWrapper<Audit>().orderByDesc(Audit::getCreateTime));

        return Result.success(resultPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result reviewAudit(Long id, Integer status) {
        if (ObjectUtil.isNull(id) || ObjectUtil.isNull(status)) {
            return Result.error("参数错误");
        }

        Audit audit = auditMapper.selectById(id);
        if (ObjectUtil.isNull(audit)) {
            return Result.error("申请记录不存在");
        }
        if (audit.getStatus() != 0) {
            return Result.error("该申请已审核");
        }

        audit.setStatus(status);
        auditMapper.updateById(audit);

        if (status == 1) {
            UserRoles ur = new UserRoles();
            ur.setRoleId(2);
            userRolesMapper.update(ur, new LambdaQueryWrapper<UserRoles>()
                    .eq(UserRoles::getUserId, audit.getUserId()));
        }

        return Result.success(status == 1 ? "审核通过" : "已拒绝");
    }
}
