package com.itxinfei.auth.goods.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.auth.goods.dao.GoodsInfoMapper;
import com.itxinfei.auth.goods.entity.GoodsInfo;
import com.itxinfei.auth.goods.service.GoodsInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GoodsInfoServiceImpl extends ServiceImpl<GoodsInfoMapper, GoodsInfo> implements GoodsInfoService {
}