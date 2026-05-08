package com.warehouse.course.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;

public class HcOnlineImportDetail {
    private Long id;
    private Long batchId;

    private String importNo;

    private String sourceType;

    private Date importDate;

    private String importedByName;

    @Excel(name = "订单类别", width = 20)
    private String orderType;

    @Excel(name = "客户名称", width = 25)
    private String customerName;

    @Excel(name = "工厂", width = 20)
    private String factoryName;

    @Excel(name = "上线单号", width = 25)
    private String onlineOrderNo;

    @Excel(name = "上线日期", width = 20, format = "yyyy-MM-dd")
    private Date onlineDate;

    @Excel(name = "客户产品编码", width = 25)
    private String customerModel;

    @Excel(name = "客户产品名称", width = 30)
    private String customerProductName;

    @Excel(name = "上线数量", width = 15)
    private BigDecimal onlineQty;

    private Integer rowNo;
    private String rowHash;
    private String rawData;
    private Date createdAt;

    @Excel(name = "错误信息", width = 30)
    private String errorMsg;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public String getImportNo() {
        return importNo;
    }

    public void setImportNo(String importNo) {
        this.importNo = importNo == null ? null : importNo.trim();
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType == null ? null : sourceType.trim();
    }

    public Date getImportDate() {
        return importDate;
    }

    public void setImportDate(Date importDate) {
        this.importDate = importDate;
    }

    public String getImportedByName() {
        return importedByName;
    }

    public void setImportedByName(String importedByName) {
        this.importedByName = importedByName == null ? null : importedByName.trim();
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType == null ? null : orderType.trim();
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName == null ? null : customerName.trim();
    }

    public String getFactoryName() {
        return factoryName;
    }

    public void setFactoryName(String factoryName) {
        this.factoryName = factoryName == null ? null : factoryName.trim();
    }

    public String getOnlineOrderNo() {
        return onlineOrderNo;
    }

    public void setOnlineOrderNo(String onlineOrderNo) {
        this.onlineOrderNo = onlineOrderNo == null ? null : onlineOrderNo.trim();
    }

    public Date getOnlineDate() {
        return onlineDate;
    }

    public void setOnlineDate(Date onlineDate) {
        this.onlineDate = onlineDate;
    }

    public String getCustomerModel() {
        return customerModel;
    }

    public void setCustomerModel(String customerModel) {
        this.customerModel = customerModel == null ? null : customerModel.trim();
    }

    public String getCustomerProductName() {
        return customerProductName;
    }

    public void setCustomerProductName(String customerProductName) {
        this.customerProductName = customerProductName == null ? null : customerProductName.trim();
    }

    public BigDecimal getOnlineQty() {
        return onlineQty;
    }

    public void setOnlineQty(BigDecimal onlineQty) {
        this.onlineQty = onlineQty;
    }

    public Integer getRowNo() {
        return rowNo;
    }

    public void setRowNo(Integer rowNo) {
        this.rowNo = rowNo;
    }

    public String getRowHash() {
        return rowHash;
    }

    public void setRowHash(String rowHash) {
        this.rowHash = rowHash == null ? null : rowHash.trim();
    }

    public String getRawData() {
        return rawData;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
}
