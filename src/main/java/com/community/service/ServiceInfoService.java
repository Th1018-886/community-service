package com.community.service;

import com.community.entity.ServiceInfo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ServiceInfoService extends IService<ServiceInfo> {

    /**
     * 提交服务申请：保存申请并通知管理员。
     */
    boolean submit(ServiceInfo serviceInfo);

    /**
     * 修改服务申请：状态变化时通知申请人。
     */
    boolean updateStatus(ServiceInfo serviceInfo);
}
