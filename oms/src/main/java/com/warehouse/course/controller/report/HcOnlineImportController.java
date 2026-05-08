package com.warehouse.course.controller.report;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.params.ExcelExportEntity;
import com.github.pagehelper.PageInfo;
import com.warehouse.course.common.exception.WmsException;
import com.warehouse.course.common.result.ResultCode;
import com.warehouse.course.common.result.ResultObject;
import com.warehouse.course.common.result.ResultResponse;
import com.warehouse.course.entity.HcOnlineImportDetail;
import com.warehouse.course.service.HcOnlineImportService;
import com.warehouse.course.util.CommonUtil;
import com.warehouse.course.util.ExportExcelStyleUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/hcOnlineImport")
public class HcOnlineImportController {
    private static final Logger log = LoggerFactory.getLogger(HcOnlineImportController.class);

    @Autowired
    private HcOnlineImportService hcOnlineImportService;

    @RequestMapping("/getOnlineImportPageList")
    public ResultObject<Object> getOnlineImportPageList(@RequestBody(required = false) Map<String, Object> map) {
        try {
            if (map == null) {
                map = new HashMap<String, Object>();
            }
            PageInfo<HcOnlineImportDetail> pageInfo = hcOnlineImportService.getOnlineImportPageList(map);
            return ResultResponse.page(ResultCode.SUCCESS.code, "查询成功!", pageInfo.getTotal(), pageInfo.getList());
        } catch (Exception e) {
            e.printStackTrace();
            log.error(CommonUtil.insertException(e));
            return ResultResponse.make(ResultCode.INTERNAL_SERVER_ERROR.code, "系统内部查询异常，查询失败");
        }
    }

    @RequestMapping("/exportOnlineImportTemplate")
    public void exportOnlineImportTemplate(HttpServletRequest request, HttpServletResponse response) {
        try {
            ExportParams params = new ExportParams();
            List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
            List<ExcelExportEntity> excel = new ArrayList<ExcelExportEntity>();
            excel.add(new ExcelExportEntity("订单类别", "orderType", 20));
            excel.add(new ExcelExportEntity("客户名称", "customerName", 25));
            excel.add(new ExcelExportEntity("工厂", "factoryName", 20));
            excel.add(new ExcelExportEntity("上线单号", "onlineOrderNo", 25));
            excel.add(new ExcelExportEntity("上线日期", "onlineDate", 20));
            excel.add(new ExcelExportEntity("客户产品编码", "customerModel", 25));
            excel.add(new ExcelExportEntity("客户产品名称", "customerProductName", 30));
            excel.add(new ExcelExportEntity("上线数量", "onlineQty", 15));
            Workbook workbook = ExcelExportUtil.exportExcel(params, excel, list);
            response.setHeader("content-Type", "application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("上线数据导入模板", "UTF-8") + ".xls");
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

    @RequestMapping("/getOnlineImportPerspective")
    public ResultObject<Object> getOnlineImportPerspective(@RequestBody(required = false) Map<String, Object> map) {
        try {
            if (map == null) {
                map = new HashMap<String, Object>();
            }
            // 按导入日期和上线日期返回交叉统计数据，前端据此渲染透视表。
            return ResultResponse.make(ResultCode.SUCCESS.code, "查询成功!", hcOnlineImportService.getOnlineImportPerspective(map));
        } catch (Exception e) {
            e.printStackTrace();
            log.error(CommonUtil.insertException(e));
            if (e instanceof WmsException) {
                return ResultResponse.make(ResultCode.INTERNAL_SERVER_ERROR.code, e.getMessage());
            }
            return ResultResponse.make(ResultCode.INTERNAL_SERVER_ERROR.code, "系统内部查询异常，查询失败");
        }
    }

    @RequestMapping("/importOnlineData")
    public ResultObject<Object> importOnlineData(@RequestParam(value = "file") MultipartFile file,
                                                 @RequestParam(value = "sourceType") String sourceType,
                                                 HttpServletResponse response) {
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName) || !(fileName.endsWith(".xls") || fileName.endsWith(".xlsx"))) {
            return ResultResponse.make(ResultCode.INTERNAL_SERVER_ERROR.code, "文件后缀必须是xls或是xlsx");
        }
        try {
            ImportParams params = new ImportParams();
            params.setHeadRows(1);
            InputStream inputStream = file.getInputStream();
            // Excel字段通过HcOnlineImportDetail上的@Excel注解映射，模板列名需保持一致。
            List<HcOnlineImportDetail> detailList = ExcelImportUtil.importExcel(inputStream, HcOnlineImportDetail.class, params);
            hcOnlineImportService.importOnlineData(sourceType, detailList);
            response.addHeader("code", "200");
            return ResultResponse.make(ResultCode.SUCCESS.code, "导入成功");
        } catch (Exception e) {
            e.printStackTrace();
            log.error(CommonUtil.insertException(e));
            if (e instanceof WmsException) {
                return ResultResponse.make(ResultCode.INTERNAL_SERVER_ERROR.code, e.getMessage());
            }
            return ResultResponse.make(ResultCode.INTERNAL_SERVER_ERROR.code, "导入异常");
        }
    }

    @RequestMapping("/exportOnlineImport")
    public void exportOnlineImport(@RequestBody Map<String, Object> map, HttpServletResponse response) {
        try {
            if (map == null) {
                map = new HashMap<String, Object>();
            }
            List<HcOnlineImportDetail> list = hcOnlineImportService.exportOnlineImportList(map);
            ExportParams params = new ExportParams("上线数据明细", "上线数据明细");
            params.setStyle(ExportExcelStyleUtil.class);
            Workbook workbook = ExcelExportUtil.exportExcel(params, buildExportColumns(), buildExportRows(list));
            response.setHeader("content-Type", "application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("上线数据明细", "UTF-8") + ".xls");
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
        excel.add(new ExcelExportEntity("订单类别", "orderType", 20));
        excel.add(new ExcelExportEntity("客户名称", "customerName", 25));
        excel.add(new ExcelExportEntity("工厂", "factoryName", 20));
        excel.add(new ExcelExportEntity("上线单号", "onlineOrderNo", 25));
        excel.add(new ExcelExportEntity("上线日期", "onlineDate", 20));
        excel.add(new ExcelExportEntity("客户产品编码", "customerModel", 25));
        excel.add(new ExcelExportEntity("客户产品名称", "customerProductName", 30));
        excel.add(new ExcelExportEntity("上线数量", "onlineQty", 15));
        excel.add(new ExcelExportEntity("导入编号", "importNo", 25));
        excel.add(new ExcelExportEntity("导入日期", "importDate", 20));
        excel.add(new ExcelExportEntity("导入人", "importedByName", 20));
        return excel;
    }

    private List<Map<String, Object>> buildExportRows(List<HcOnlineImportDetail> list) {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (HcOnlineImportDetail detail : list) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("orderType", detail.getOrderType());
            row.put("customerName", detail.getCustomerName());
            row.put("factoryName", detail.getFactoryName());
            row.put("onlineOrderNo", detail.getOnlineOrderNo());
            row.put("onlineDate", detail.getOnlineDate() == null ? "" : dateFormat.format(detail.getOnlineDate()));
            row.put("customerModel", detail.getCustomerModel());
            row.put("customerProductName", detail.getCustomerProductName());
            row.put("onlineQty", detail.getOnlineQty());
            row.put("importNo", detail.getImportNo());
            row.put("importDate", detail.getImportDate() == null ? "" : dateTimeFormat.format(detail.getImportDate()));
            row.put("importedByName", detail.getImportedByName());
            rows.add(row);
        }
        return rows;
    }
}
