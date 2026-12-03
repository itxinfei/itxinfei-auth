package com.itxinfei.xfqx.goods.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itxinfei.xfqx.goods.dao.GoodsInfoMapper;
import com.itxinfei.xfqx.goods.entity.GoodsInfo;
import com.itxinfei.xfqx.goods.service.GoodsInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GoodsInfoServiceImpl extends ServiceImpl<GoodsInfoMapper, GoodsInfo> implements GoodsInfoService {
}