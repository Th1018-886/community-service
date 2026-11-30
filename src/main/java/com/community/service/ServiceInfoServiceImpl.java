package com.community.service;

import com.community.entity.ServiceInfo;
import com.community.mapper.ServiceInfoMapper;
import com.community.service.ServiceInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ServiceInfoServiceImpl extends ServiceImpl<ServiceInfoMapper, ServiceInfo> implements ServiceInfoService {
}
