package com.warehouse.course.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.warehouse.course.common.base.MybatisPage;
import com.warehouse.course.common.exception.WmsException;
import com.warehouse.course.entity.HcOnlineImportBatch;
import com.warehouse.course.entity.HcOnlineImportDateStat;
import com.warehouse.course.entity.HcOnlineImportDetail;
import com.warehouse.course.entity.HcOnlineImportDiff;
import com.warehouse.course.mapper.HcOnlineImportMapper;
import com.warehouse.course.service.HcOnlineImportService;
import com.warehouse.course.util.CommonUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Transactional
public class HcOnlineImportServiceImpl implements HcOnlineImportService {
    @Autowired
    private HcOnlineImportMapper hcOnlineImportMapper;

    @Override
    public PageInfo<HcOnlineImportDetail> getOnlineImportPageList(Map<String, Object> map) {
        MybatisPage.getPageSize(map);
        PageHelper.startPage(MybatisPage.page, MybatisPage.limit);
        List<HcOnlineImportDetail> list = hcOnlineImportMapper.getOnlineImportPageList(map);
        return new PageInfo<HcOnlineImportDetail>(list);
    }

    @Override
    public void importOnlineData(String sourceType, List<HcOnlineImportDetail> detailList) {
        if (StringUtils.isEmpty(sourceType)) {
            throw new WmsException("数据来源不能为空");
        }
        if (detailList == null || detailList.size() == 0) {
            throw new WmsException("上传文件为空");
        }
        // 一个模板批次可包含多个上线日期，后续覆盖校验必须按上线日期分别处理。
        Map<String, List<HcOnlineImportDetail>> dateDetailMap = groupByOnlineDate(detailList);
        checkDateTotalCount(sourceType, dateDetailMap);

        Date now = new Date();
        String importNo = buildImportNo(sourceType);
        HcOnlineImportBatch batch = new HcOnlineImportBatch();
        batch.setImportNo(importNo);
        batch.setSourceType(sourceType);
        batch.setImportDate(now);
        batch.setImportedByName(getRealName());
        batch.setTotalCount(detailList.size());
        batch.setStatus("SUCCESS");
        batch.setCreatedAt(now);
        hcOnlineImportMapper.insertBatch(batch);

        for (int i = 0; i < detailList.size(); i++) {
            HcOnlineImportDetail detail = detailList.get(i);
            detail.setBatchId(batch.getId());
            detail.setImportNo(importNo);
            detail.setSourceType(sourceType);
            detail.setRowNo(i + 2);
            // 行哈希用于和上一当前批次比较，判断同一业务键下内容是否发生变化。
            detail.setRowHash(buildRowHash(detail));
            detail.setRawData(JSON.toJSONString(detail));
            detail.setCreatedAt(now);
            hcOnlineImportMapper.insertDetail(detail);
        }

        for (Map.Entry<String, List<HcOnlineImportDetail>> entry : dateDetailMap.entrySet()) {
            Date onlineDate = entry.getValue().get(0).getOnlineDate();
            HcOnlineImportDateStat previous = hcOnlineImportMapper.selectCurrentDateStat(sourceType, onlineDate);
            List<HcOnlineImportDetail> oldDetails = previous == null ? new ArrayList<HcOnlineImportDetail>() :
                    hcOnlineImportMapper.selectCurrentDetails(sourceType, onlineDate);
            if (previous != null) {
                // 先记录新旧批次差异，再把该上线日期的旧统计置为非当前。
                buildDiff(sourceType, onlineDate, batch, previous, oldDetails, entry.getValue());
                hcOnlineImportMapper.updateCurrentDateStatInvalid(sourceType, onlineDate);
            }

            // 新统计记录成为该客户来源+上线日期的当前有效数据，列表默认只透出当前有效批次。
            HcOnlineImportDateStat stat = new HcOnlineImportDateStat();
            stat.setBatchId(batch.getId());
            stat.setImportNo(importNo);
            stat.setSourceType(sourceType);
            stat.setOnlineDate(onlineDate);
            stat.setTotalCount(entry.getValue().size());
            stat.setPreviousBatchId(previous == null ? null : previous.getBatchId());
            stat.setPreviousTotalCount(previous == null ? null : previous.getTotalCount());
            stat.setIsCurrent(1);
            stat.setCheckStatus("PASS");
            stat.setCreatedAt(now);
            hcOnlineImportMapper.insertDateStat(stat);
        }
    }

    @Override
    public List<HcOnlineImportDetail> exportOnlineImportList(Map<String, Object> map) {
        return hcOnlineImportMapper.exportOnlineImportList(map);
    }

    @Override
    public Map<String, Object> getOnlineImportPerspective(Map<String, Object> map) {
        List<Map<String, Object>> sourceList = hcOnlineImportMapper.getOnlineImportPerspectiveData(map);
        LinkedHashSet<String> columnSet = new LinkedHashSet<String>();
        LinkedHashMap<String, Map<String, Object>> rowMap = new LinkedHashMap<String, Map<String, Object>>();
        LinkedHashMap<String, Integer> totalValueMap = new LinkedHashMap<String, Integer>();
        int allTotal = 0;

        // 将数据库返回的导入日期/上线日期/条数三元组组装成前端可直接渲染的交叉表结构。
        for (Map<String, Object> item : sourceList) {
            String importDate = stringValue(item.get("importDate"));
            String onlineDate = stringValue(item.get("onlineDate"));
            int totalCount = intValue(item.get("totalCount"));
            columnSet.add(onlineDate);

            Map<String, Object> row = rowMap.get(importDate);
            if (row == null) {
                row = new LinkedHashMap<String, Object>();
                row.put("importDate", importDate);
                row.put("values", new LinkedHashMap<String, Integer>());
                row.put("total", 0);
                rowMap.put(importDate, row);
            }

            Map<String, Integer> values = (Map<String, Integer>) row.get("values");
            values.put(onlineDate, totalCount);
            row.put("total", intValue(row.get("total")) + totalCount);
            totalValueMap.put(onlineDate, intValue(totalValueMap.get(onlineDate)) + totalCount);
            allTotal += totalCount;
        }

        Map<String, Object> totalRow = new LinkedHashMap<String, Object>();
        totalRow.put("importDate", "总计");
        totalRow.put("values", totalValueMap);
        totalRow.put("total", allTotal);

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("rowTitle", "导入日期");
        result.put("columnTitle", "上线日期");
        result.put("valueTitle", "导入条数");
        result.put("columns", new ArrayList<String>(columnSet));
        result.put("rows", new ArrayList<Map<String, Object>>(rowMap.values()));
        result.put("totalRow", totalRow);
        return result;
    }

    private Map<String, List<HcOnlineImportDetail>> groupByOnlineDate(List<HcOnlineImportDetail> detailList) {
        Map<String, List<HcOnlineImportDetail>> result = new LinkedHashMap<String, List<HcOnlineImportDetail>>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (int i = 0; i < detailList.size(); i++) {
            HcOnlineImportDetail detail = detailList.get(i);
            String errorMsg = validateDetail(detail);
            if (StringUtils.isNotEmpty(errorMsg)) {
                throw new WmsException("第" + (i + 2) + "行：" + errorMsg);
            }
            String dateKey = sdf.format(detail.getOnlineDate());
            if (!result.containsKey(dateKey)) {
                result.put(dateKey, new ArrayList<HcOnlineImportDetail>());
            }
            result.get(dateKey).add(detail);
        }
        return result;
    }

    private void checkDateTotalCount(String sourceType, Map<String, List<HcOnlineImportDetail>> dateDetailMap) {
        for (List<HcOnlineImportDetail> details : dateDetailMap.values()) {
            HcOnlineImportDateStat previous = hcOnlineImportMapper.selectCurrentDateStat(sourceType, details.get(0).getOnlineDate());
            // 同一客户来源、同一上线日期再次导入时，本次条数必须大于等于上一当前批次条数。
            if (previous != null && details.size() < previous.getTotalCount()) {
                throw new WmsException("上线日期" + new SimpleDateFormat("yyyy-MM-dd").format(details.get(0).getOnlineDate())
                        + "本次导入" + details.size() + "条，小于上一次" + previous.getTotalCount() + "条，不允许导入");
            }
        }
    }

    private String validateDetail(HcOnlineImportDetail detail) {
        StringBuilder msg = new StringBuilder();
        if (StringUtils.isEmpty(detail.getOrderType())) {
            msg.append("订单类别不能为空；");
        }
        if (StringUtils.isEmpty(detail.getCustomerName())) {
            msg.append("客户名称不能为空；");
        }
        if (StringUtils.isEmpty(detail.getFactoryName())) {
            msg.append("工厂不能为空；");
        }
        if (StringUtils.isEmpty(detail.getOnlineOrderNo())) {
            msg.append("上线单号不能为空；");
        }
        if (detail.getOnlineDate() == null) {
            msg.append("上线日期不能为空；");
        }
        if (StringUtils.isEmpty(detail.getCustomerModel())) {
            msg.append("客户产品编码不能为空；");
        }
        if (StringUtils.isEmpty(detail.getCustomerProductName())) {
            msg.append("客户产品名称不能为空；");
        }
        if (detail.getOnlineQty() == null) {
            msg.append("上线数量不能为空；");
        } else if (detail.getOnlineQty().compareTo(BigDecimal.ZERO) < 0) {
            msg.append("上线数量不能小于0；");
        }
        return msg.toString();
    }

    private void buildDiff(String sourceType, Date onlineDate, HcOnlineImportBatch batch,
                           HcOnlineImportDateStat previous, List<HcOnlineImportDetail> oldDetails,
                           List<HcOnlineImportDetail> newDetails) {
        // 以“上线单号+客户产品编码”为业务键比较新旧批次，生成新增、变更、减少记录。
        Map<String, HcOnlineImportDetail> oldMap = toDetailMap(oldDetails);
        Map<String, HcOnlineImportDetail> newMap = toDetailMap(newDetails);
        for (Map.Entry<String, HcOnlineImportDetail> entry : newMap.entrySet()) {
            HcOnlineImportDetail oldDetail = oldMap.get(entry.getKey());
            HcOnlineImportDetail newDetail = entry.getValue();
            if (oldDetail == null) {
                insertDiff(sourceType, onlineDate, batch, previous, "ADDED", entry.getKey(), oldDetail, newDetail);
            } else if (!StringUtils.equals(oldDetail.getRowHash(), newDetail.getRowHash())) {
                insertDiff(sourceType, onlineDate, batch, previous, "CHANGED", entry.getKey(), oldDetail, newDetail);
            }
        }
        for (Map.Entry<String, HcOnlineImportDetail> entry : oldMap.entrySet()) {
            if (!newMap.containsKey(entry.getKey())) {
                insertDiff(sourceType, onlineDate, batch, previous, "REMOVED", entry.getKey(), entry.getValue(), null);
            }
        }
    }

    private Map<String, HcOnlineImportDetail> toDetailMap(List<HcOnlineImportDetail> details) {
        Map<String, HcOnlineImportDetail> result = new LinkedHashMap<String, HcOnlineImportDetail>();
        for (HcOnlineImportDetail detail : details) {
            result.put(buildBusinessKey(detail), detail);
        }
        return result;
    }

    private void insertDiff(String sourceType, Date onlineDate, HcOnlineImportBatch batch, HcOnlineImportDateStat previous,
                            String diffType, String businessKey, HcOnlineImportDetail oldDetail, HcOnlineImportDetail newDetail) {
        HcOnlineImportDiff diff = new HcOnlineImportDiff();
        diff.setSourceType(sourceType);
        diff.setOnlineDate(onlineDate);
        diff.setNewBatchId(batch.getId());
        diff.setNewImportNo(batch.getImportNo());
        diff.setOldBatchId(previous.getBatchId());
        diff.setOldImportNo(previous.getImportNo());
        diff.setDiffType(diffType);
        diff.setBusinessKey(businessKey);
        fillOldDiff(diff, oldDetail);
        fillNewDiff(diff, newDetail);
        hcOnlineImportMapper.insertDiff(diff);
    }

    private void fillOldDiff(HcOnlineImportDiff diff, HcOnlineImportDetail detail) {
        if (detail == null) {
            return;
        }
        diff.setOldDetailId(detail.getId());
        diff.setOldOrderType(detail.getOrderType());
        diff.setOldCustomerName(detail.getCustomerName());
        diff.setOldFactoryName(detail.getFactoryName());
        diff.setOldOnlineOrderNo(detail.getOnlineOrderNo());
        diff.setOldCustomerModel(detail.getCustomerModel());
        diff.setOldCustomerProductName(detail.getCustomerProductName());
        diff.setOldOnlineQty(detail.getOnlineQty());
        diff.setOldRowHash(detail.getRowHash());
    }

    private void fillNewDiff(HcOnlineImportDiff diff, HcOnlineImportDetail detail) {
        if (detail == null) {
            return;
        }
        diff.setNewDetailId(detail.getId());
        diff.setNewOrderType(detail.getOrderType());
        diff.setNewCustomerName(detail.getCustomerName());
        diff.setNewFactoryName(detail.getFactoryName());
        diff.setNewOnlineOrderNo(detail.getOnlineOrderNo());
        diff.setNewCustomerModel(detail.getCustomerModel());
        diff.setNewCustomerProductName(detail.getCustomerProductName());
        diff.setNewOnlineQty(detail.getOnlineQty());
        diff.setNewRowHash(detail.getRowHash());
    }

    private String buildBusinessKey(HcOnlineImportDetail detail) {
        // 当前业务键按需求暂定为上线单号+客户产品编码，后续模板若允许重复行再扩展。
        return trim(detail.getOnlineOrderNo()) + "|" + trim(detail.getCustomerModel());
    }

    private String buildRowHash(HcOnlineImportDetail detail) {
        return sha256Hex(trim(detail.getOrderType()) + "|" + trim(detail.getCustomerName()) + "|"
                + trim(detail.getFactoryName()) + "|" + trim(detail.getOnlineOrderNo()) + "|"
                + detail.getOnlineDate().getTime() + "|" + trim(detail.getCustomerModel()) + "|"
                + trim(detail.getCustomerProductName()) + "|" + detail.getOnlineQty());
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(Charset.forName("UTF-8")));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                String item = Integer.toHexString(0xff & b);
                if (item.length() == 1) {
                    hex.append('0');
                }
                hex.append(item);
            }
            return hex.toString();
        } catch (Exception e) {
            throw new WmsException("生成行哈希失败");
        }
    }

    private String buildImportNo(String sourceType) {
        return sourceType + "-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }

    private String getRealName() {
        try {
            if (CommonUtil.getUserBySecurity() != null) {
                return CommonUtil.getUserBySecurity().getRealname();
            }
        } catch (Exception e) {
            return "系统";
        }
        return "系统";
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }

    private int intValue(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }
}
