package com.warehouse.course.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.warehouse.course.common.base.MybatisPage;
import com.warehouse.course.entity.HcStockinSettlementSalesDetail;
import com.warehouse.course.mapper.HcStockinSettlementSalesDetailMapper;
import com.warehouse.course.service.HcStockinSettlementSalesDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class HcStockinSettlementSalesDetailServiceImpl implements HcStockinSettlementSalesDetailService {
    @Autowired
    private HcStockinSettlementSalesDetailMapper hcStockinSettlementSalesDetailMapper;

    @Override
    public PageInfo<HcStockinSettlementSalesDetail> getPageList(Map<String, Object> map) {
        MybatisPage.getPageSize(map);
        PageHelper.startPage(MybatisPage.page, MybatisPage.limit);
        List<HcStockinSettlementSalesDetail> list = hcStockinSettlementSalesDetailMapper.getPageList(map);
        return new PageInfo<HcStockinSettlementSalesDetail>(list);
    }

    @Override
    public List<HcStockinSettlementSalesDetail> exportList(Map<String, Object> map) {
        return hcStockinSettlementSalesDetailMapper.exportList(map);
    }
}
