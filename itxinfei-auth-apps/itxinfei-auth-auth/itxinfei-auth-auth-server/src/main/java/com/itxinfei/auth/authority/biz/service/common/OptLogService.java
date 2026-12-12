package com.itxinfei.auth.authority.biz.service.common;
import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.auth.authority.entity.common.OptLog;
import com.itxinfei.auth.log.entity.OptLogDTO;
/**
 * 业务接口
 * 操作日志
 */
public interface OptLogService extends IService<OptLog> {
    /**
     * 保存日志
     */
    boolean save(OptLogDTO entity);
}
