package com.muse.userserver.service;

import com.muse.commonbase.result.Result;

public interface AuditService {

    Result applyAudit(String reason);

    Result getAuditList(Integer pageNum, Integer pageSize);

    Result reviewAudit(Long id, Integer status);
}
