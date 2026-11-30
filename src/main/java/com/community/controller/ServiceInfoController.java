package com.community.controller;

import com.community.entity.Message;
import com.community.entity.ServiceInfo;
import com.community.service.MessageService;
import com.community.service.ServiceInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/service")
public class ServiceInfoController {

    @Autowired
    private ServiceInfoService serviceInfoService;

    // 注入消息service，新增申请的时候自动发消息
    @Autowired
    private MessageService messageService;

    // 查询列表接口（原来的）
    @GetMapping("/list")
    public List<ServiceInfo> list(){
        return serviceInfoService.list();
    }

    // ========== 新增接口，就是我们要创建的 ==========
    @PostMapping("/add")
    public boolean add(@RequestBody ServiceInfo serviceInfo){
        // 默认状态：待处理
        serviceInfo.setStatus("待处理");
        // 保存服务申请数据
        boolean saveResult = serviceInfoService.save(serviceInfo);
        // 如果保存成功，自动给管理员（id=1）生成消息
        if(saveResult){
            Message msg = new Message();
            msg.setReceiveUserId(1);
            msg.setContent("有新的社区服务申请，请查看");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            msg.setCreateTime(sdf.format(new Date()));
            messageService.save(msg);
        }
        return saveResult;
    }
}
