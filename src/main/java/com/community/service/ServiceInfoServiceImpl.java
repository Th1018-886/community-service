package com.community.service;

import com.community.entity.ServiceInfo;
import com.community.entity.User;
import com.community.mapper.ServiceInfoMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceInfoServiceImpl extends ServiceImpl<ServiceInfoMapper, ServiceInfo> implements ServiceInfoService {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    /**
     * 提交服务申请。
     * 1. 强制设置初始状态为“待处理”；
     * 2. 保存到 service_info；
     * 3. 查询所有管理员，逐个写入 message 通知（多端联动的核心）。
     */
    @Override
    @Transactional
    public boolean submit(ServiceInfo serviceInfo) {
        if (serviceInfo == null || serviceInfo.getTitle() == null || serviceInfo.getTitle().trim().isEmpty()) {
            return false;
        }
        serviceInfo.setStatus("待处理");
        boolean saved = save(serviceInfo);
        if (saved) {
            // 通知所有管理员：有新申请
            List<User> admins = userService.lambdaQuery()
                    .eq(User::getRole, "ADMIN")
                    .list();
            for (User admin : admins) {
                messageService.notify(
                        admin.getId(),
                        "有新的社区服务申请：" + serviceInfo.getTitle() + "，请及时处理"
                );
            }
            // 给申请人一条提交成功回执，居民端消息页可查看
            if (serviceInfo.getUserId() != null) {
                messageService.notify(
                        serviceInfo.getUserId(),
                        "您的服务申请【" + serviceInfo.getTitle() + "】已提交，等待管理员处理"
                );
            }
        }
        return saved;
    }

    /**
     * 修改服务申请。
     * 先查出旧数据，再更新；如果状态发生变化，就给申请人发一条消息。
     */
    @Override
    @Transactional
    public boolean updateStatus(ServiceInfo serviceInfo) {
        if (serviceInfo == null || serviceInfo.getId() == null) {
            return false;
        }
        ServiceInfo old = getById(serviceInfo.getId());
        if (old == null) {
            return false;
        }
        boolean statusChanged = serviceInfo.getStatus() != null
                && !serviceInfo.getStatus().equals(old.getStatus());
        boolean updated = updateById(serviceInfo);
        if (updated && statusChanged && old.getUserId() != null) {
            messageService.notify(
                    old.getUserId(),
                    "您的服务申请【" + old.getTitle() + "】状态已更新为：" + serviceInfo.getStatus()
            );
        }
        return updated;
    }
}
