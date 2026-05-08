package com.warehouse.course.entity;

import java.math.BigDecimal;
import java.util.Date;

public class HcStockinSettlementSalesDetail {
    private Long id;
    private Long dailyReportId;
    private String settlementMethod;
    private String orderType;
    private String customerName;
    private String factoryName;
    private Date businessDate;
    private String businessNo;
    private String customerModel;
    private String customerProductName;
    private BigDecimal businessQty;
    private BigDecimal convertedQty;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private String productType;
    private String dailyProductCategory;
    private String businessType;
    private String sourceDetailId;
    private String priceSource;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDailyReportId() {
        return dailyReportId;
    }

    public void setDailyReportId(Long dailyReportId) {
        this.dailyReportId = dailyReportId;
    }

    public String getSettlementMethod() {
        return settlementMethod;
    }

    public void setSettlementMethod(String settlementMethod) {
        this.settlementMethod = settlementMethod == null ? null : settlementMethod.trim();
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

    public Date getBusinessDate() {
        return businessDate;
    }

    public void setBusinessDate(Date businessDate) {
        this.businessDate = businessDate;
    }

    public String getBusinessNo() {
        return businessNo;
    }

    public void setBusinessNo(String businessNo) {
        this.businessNo = businessNo == null ? null : businessNo.trim();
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

    public BigDecimal getBusinessQty() {
        return businessQty;
    }

    public void setBusinessQty(BigDecimal businessQty) {
        this.businessQty = businessQty;
    }

    public BigDecimal getConvertedQty() {
        return convertedQty;
    }

    public void setConvertedQty(BigDecimal convertedQty) {
        this.convertedQty = convertedQty;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType == null ? null : productType.trim();
    }

    public String getDailyProductCategory() {
        return dailyProductCategory;
    }

    public void setDailyProductCategory(String dailyProductCategory) {
        this.dailyProductCategory = dailyProductCategory == null ? null : dailyProductCategory.trim();
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType == null ? null : businessType.trim();
    }

    public String getSourceDetailId() {
        return sourceDetailId;
    }

    public void setSourceDetailId(String sourceDetailId) {
        this.sourceDetailId = sourceDetailId == null ? null : sourceDetailId.trim();
    }

    public String getPriceSource() {
        return priceSource;
    }

    public void setPriceSource(String priceSource) {
        this.priceSource = priceSource == null ? null : priceSource.trim();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
