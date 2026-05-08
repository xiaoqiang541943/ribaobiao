package com.warehouse.course.service;

import com.github.pagehelper.PageInfo;
import com.warehouse.course.entity.HcStockinSettlementSalesDetail;

import java.util.List;
import java.util.Map;

public interface HcStockinSettlementSalesDetailService {
    PageInfo<HcStockinSettlementSalesDetail> getPageList(Map<String, Object> map);

    List<HcStockinSettlementSalesDetail> exportList(Map<String, Object> map);
}
