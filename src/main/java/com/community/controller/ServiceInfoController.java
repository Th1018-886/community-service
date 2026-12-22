package com.community.controller;

import com.community.entity.ServiceInfo;
import com.community.service.ServiceInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 社区服务申请接口。
 * 对应数据表：service_info；新增/状态变化时会向 message 表写通知。
 */
@RestController
@RequestMapping("/service")
public class ServiceInfoController {

    @Autowired
    private ServiceInfoService serviceInfoService;

    /**
     * 查询服务申请列表。
     * 不传 userId：管理员查看全部；传 userId：居民端只查看自己的申请。
     */
    @GetMapping("/list")
    public List<ServiceInfo> list(@RequestParam(required = false) Integer userId) {
        if (userId != null) {
            return serviceInfoService.lambdaQuery()
                    .eq(ServiceInfo::getUserId, userId)
                    .orderByDesc(ServiceInfo::getId)
                    .list();
        }
        return serviceInfoService.lambdaQuery()
                .orderByDesc(ServiceInfo::getId)
                .list();
    }

    /**
     * 居民提交服务申请。
     * 业务层会写入 service_info，并给所有管理员写入 message 通知。
     */
    @PostMapping("/add")
    public boolean add(@RequestBody ServiceInfo serviceInfo) {
        return serviceInfoService.submit(serviceInfo);
    }

    /**
     * 修改服务申请。
     * 业务层检测状态是否变化，变化时给申请人写入 message 通知。
     */
    @PutMapping("/update")
    public boolean update(@RequestBody ServiceInfo serviceInfo) {
        return serviceInfoService.updateStatus(serviceInfo);
    }

    /**
     * 删除服务申请。
     */
    @DeleteMapping({"/{id}", "/delete/{id}"})
    public boolean delete(@PathVariable Integer id) {
        return serviceInfoService.removeById(id);
    }
}
