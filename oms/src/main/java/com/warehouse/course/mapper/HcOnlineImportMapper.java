package com.warehouse.course.mapper;

import com.warehouse.course.entity.HcOnlineImportBatch;
import com.warehouse.course.entity.HcOnlineImportDateStat;
import com.warehouse.course.entity.HcOnlineImportDetail;
import com.warehouse.course.entity.HcOnlineImportDiff;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface HcOnlineImportMapper {
    int insertBatch(HcOnlineImportBatch record);

    int insertDateStat(HcOnlineImportDateStat record);

    int insertDetail(HcOnlineImportDetail record);

    int insertDiff(HcOnlineImportDiff record);

    HcOnlineImportDateStat selectCurrentDateStat(@Param("sourceType") String sourceType, @Param("onlineDate") Date onlineDate);

    List<HcOnlineImportDetail> selectCurrentDetails(@Param("sourceType") String sourceType, @Param("onlineDate") Date onlineDate);

    int updateCurrentDateStatInvalid(@Param("sourceType") String sourceType, @Param("onlineDate") Date onlineDate);

    List<HcOnlineImportDetail> getOnlineImportPageList(Map<String, Object> map);

    List<HcOnlineImportDetail> exportOnlineImportList(Map<String, Object> map);

    List<Map<String, Object>> getOnlineImportPerspectiveData(Map<String, Object> map);
}
