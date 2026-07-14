package com.muse.userserver.controller;

import com.muse.commonbase.result.Result;
import com.muse.userserver.service.AuditService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class AuditController {

    @Resource
    private AuditService auditService;

    @PostMapping("/applyAudit")
    public Result applyAudit(@RequestBody Map<String, String> body) {
        String reason = body.getOrDefault("reason", "");
        return auditService.applyAudit(reason);
    }

    @GetMapping("/auditList")
    public Result getAuditList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return auditService.getAuditList(pageNum, pageSize);
    }

    @PostMapping("/reviewAudit")
    public Result reviewAudit(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Integer status = Integer.valueOf(body.get("status").toString());
        return auditService.reviewAudit(id, status);
    }
}
