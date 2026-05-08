package com.warehouse.course.service;

import com.github.pagehelper.PageInfo;
import com.warehouse.course.entity.HcOnlineImportDetail;

import java.util.List;
import java.util.Map;

public interface HcOnlineImportService {
    PageInfo<HcOnlineImportDetail> getOnlineImportPageList(Map<String, Object> map);

    void importOnlineData(String sourceType, List<HcOnlineImportDetail> detailList);

    List<HcOnlineImportDetail> exportOnlineImportList(Map<String, Object> map);

    Map<String, Object> getOnlineImportPerspective(Map<String, Object> map);
}
