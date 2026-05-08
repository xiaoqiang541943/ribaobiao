package com.warehouse.course.controller.report;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import com.github.pagehelper.PageInfo;
import com.warehouse.course.common.result.ResultCode;
import com.warehouse.course.common.result.ResultObject;
import com.warehouse.course.common.result.ResultResponse;
import com.warehouse.course.entity.HcStockinSettlementSalesDetail;
import com.warehouse.course.service.HcStockinSettlementSalesDetailService;
import com.warehouse.course.util.CommonUtil;
import com.warehouse.course.util.ExportExcelStyleUtil;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/hcStockinSettlementSalesDetail")
public class HcStockinSettlementSalesDetailController {
    private static final Logger log = LoggerFactory.getLogger(HcStockinSettlementSalesDetailController.class);

    @Autowired
    private HcStockinSettlementSalesDetailService hcStockinSettlementSalesDetailService;

    @RequestMapping("/getPageList")
    public ResultObject<Object> getPageList(@RequestBody(required = false) Map<String, Object> map) {
        try {
            if (map == null) {
                map = new HashMap<String, Object>();
            }
            PageInfo<HcStockinSettlementSalesDetail> pageInfo = hcStockinSettlementSalesDetailService.getPageList(map);
            return ResultResponse.page(ResultCode.SUCCESS.code, "查询成功!", pageInfo.getTotal(), pageInfo.getList());
        } catch (Exception e) {
            e.printStackTrace();
            log.error(CommonUtil.insertException(e));
            return ResultResponse.make(ResultCode.INTERNAL_SERVER_ERROR.code, "系统内部查询异常，查询失败");
        }
    }

    @RequestMapping("/export")
    public void export(@RequestBody(required = false) Map<String, Object> map, HttpServletResponse response) {
        try {
            if (map == null) {
                map = new HashMap<String, Object>();
            }
            List<HcStockinSettlementSalesDetail> list = hcStockinSettlementSalesDetailService.exportList(map);
            ExportParams params = new ExportParams("入库结算客户销量明细", "入库结算客户销量明细");
            params.setStyle(ExportExcelStyleUtil.class);
            Workbook workbook = ExcelExportUtil.exportExcel(params, buildExportColumns(), buildExportRows(list));
            response.setHeader("content-Type", "application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("入库结算客户销量明细", "UTF-8") + ".xls");
            response.addHeader("code", "" + ResultCode.SUCCESS.code);
            ServletOutputStream out = response.getOutputStream();
            workbook.write(out);
            out.flush();
            out.close();
        } catch (Exception e) {
            response.addHeader("code", "500");
            e.printStackTrace();
            log.error(CommonUtil.insertException(e));
        }
    }

    private List<ExcelExportEntity> buildExportColumns() {
        List<ExcelExportEntity> excel = new ArrayList<ExcelExportEntity>();
        excel.add(new ExcelExportEntity("结算方式", "settlementMethod", 18));
        excel.add(new ExcelExportEntity("订单类型", "orderType", 20));
        excel.add(new ExcelExportEntity("客户名称", "customerName", 25));
        excel.add(new ExcelExportEntity("工厂", "factoryName", 20));
        excel.add(new ExcelExportEntity("发货/退货日期", "businessDate", 20));
        excel.add(new ExcelExportEntity("发货/退货单号", "businessNo", 25));
        excel.add(new ExcelExportEntity("客户产品编码", "customerModel", 25));
        excel.add(new ExcelExportEntity("客户产品名称", "customerProductName", 30));
        excel.add(new ExcelExportEntity("发货/退货数量", "businessQty", 18));
        excel.add(new ExcelExportEntity("折算数量", "convertedQty", 18));
        excel.add(new ExcelExportEntity("单价", "unitPrice", 15));
        excel.add(new ExcelExportEntity("金额", "amount", 15));
        excel.add(new ExcelExportEntity("产品类型", "productType", 18));
        excel.add(new ExcelExportEntity("日报产品类别", "dailyProductCategory", 18));
        excel.add(new ExcelExportEntity("业务类型", "businessType", 18));
        excel.add(new ExcelExportEntity("来源明细ID", "sourceDetailId", 22));
        excel.add(new ExcelExportEntity("价格来源", "priceSource", 20));
        excel.add(new ExcelExportEntity("日报ID", "dailyReportId", 15));
        excel.add(new ExcelExportEntity("创建时间", "createdAt", 20));
        excel.add(new ExcelExportEntity("更新时间", "updatedAt", 20));
        return excel;
    }

    private List<Map<String, Object>> buildExportRows(List<HcStockinSettlementSalesDetail> list) {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (HcStockinSettlementSalesDetail detail : list) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("settlementMethod", detail.getSettlementMethod());
            row.put("orderType", detail.getOrderType());
            row.put("customerName", detail.getCustomerName());
            row.put("factoryName", detail.getFactoryName());
            row.put("businessDate", detail.getBusinessDate() == null ? "" : dateFormat.format(detail.getBusinessDate()));
            row.put("businessNo", detail.getBusinessNo());
            row.put("customerModel", detail.getCustomerModel());
            row.put("customerProductName", detail.getCustomerProductName());
            row.put("businessQty", detail.getBusinessQty());
            row.put("convertedQty", detail.getConvertedQty());
            row.put("unitPrice", detail.getUnitPrice());
            row.put("amount", detail.getAmount());
            row.put("productType", detail.getProductType());
            row.put("dailyProductCategory", detail.getDailyProductCategory());
            row.put("businessType", detail.getBusinessType());
            row.put("sourceDetailId", detail.getSourceDetailId());
            row.put("priceSource", detail.getPriceSource());
            row.put("dailyReportId", detail.getDailyReportId());
            row.put("createdAt", detail.getCreatedAt() == null ? "" : dateTimeFormat.format(detail.getCreatedAt()));
            row.put("updatedAt", detail.getUpdatedAt() == null ? "" : dateTimeFormat.format(detail.getUpdatedAt()));
            rows.add(row);
        }
        return rows;
    }
}
