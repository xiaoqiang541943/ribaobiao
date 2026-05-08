package com.warehouse.course.mapper;

import com.warehouse.course.entity.HcStockinSettlementSalesDetail;

import java.util.List;
import java.util.Map;

public interface HcStockinSettlementSalesDetailMapper {
    List<HcStockinSettlementSalesDetail> getPageList(Map<String, Object> map);

    List<HcStockinSettlementSalesDetail> exportList(Map<String, Object> map);
}
