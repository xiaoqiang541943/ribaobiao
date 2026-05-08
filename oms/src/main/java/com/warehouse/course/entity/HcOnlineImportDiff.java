package com.warehouse.course.entity;

import java.math.BigDecimal;
import java.util.Date;

public class HcOnlineImportDiff {
    private Long id;
    private String sourceType;
    private Date onlineDate;
    private Long newBatchId;
    private String newImportNo;
    private Long oldBatchId;
    private String oldImportNo;
    private String diffType;
    private String businessKey;
    private Long oldDetailId;
    private Long newDetailId;
    private String oldOrderType;
    private String newOrderType;
    private String oldCustomerName;
    private String newCustomerName;
    private String oldFactoryName;
    private String newFactoryName;
    private String oldOnlineOrderNo;
    private String newOnlineOrderNo;
    private String oldCustomerModel;
    private String newCustomerModel;
    private String oldCustomerProductName;
    private String newCustomerProductName;
    private BigDecimal oldOnlineQty;
    private BigDecimal newOnlineQty;
    private String oldRowHash;
    private String newRowHash;
    private Date createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public Date getOnlineDate() { return onlineDate; }
    public void setOnlineDate(Date onlineDate) { this.onlineDate = onlineDate; }
    public Long getNewBatchId() { return newBatchId; }
    public void setNewBatchId(Long newBatchId) { this.newBatchId = newBatchId; }
    public String getNewImportNo() { return newImportNo; }
    public void setNewImportNo(String newImportNo) { this.newImportNo = newImportNo; }
    public Long getOldBatchId() { return oldBatchId; }
    public void setOldBatchId(Long oldBatchId) { this.oldBatchId = oldBatchId; }
    public String getOldImportNo() { return oldImportNo; }
    public void setOldImportNo(String oldImportNo) { this.oldImportNo = oldImportNo; }
    public String getDiffType() { return diffType; }
    public void setDiffType(String diffType) { this.diffType = diffType; }
    public String getBusinessKey() { return businessKey; }
    public void setBusinessKey(String businessKey) { this.businessKey = businessKey; }
    public Long getOldDetailId() { return oldDetailId; }
    public void setOldDetailId(Long oldDetailId) { this.oldDetailId = oldDetailId; }
    public Long getNewDetailId() { return newDetailId; }
    public void setNewDetailId(Long newDetailId) { this.newDetailId = newDetailId; }
    public String getOldOrderType() { return oldOrderType; }
    public void setOldOrderType(String oldOrderType) { this.oldOrderType = oldOrderType; }
    public String getNewOrderType() { return newOrderType; }
    public void setNewOrderType(String newOrderType) { this.newOrderType = newOrderType; }
    public String getOldCustomerName() { return oldCustomerName; }
    public void setOldCustomerName(String oldCustomerName) { this.oldCustomerName = oldCustomerName; }
    public String getNewCustomerName() { return newCustomerName; }
    public void setNewCustomerName(String newCustomerName) { this.newCustomerName = newCustomerName; }
    public String getOldFactoryName() { return oldFactoryName; }
    public void setOldFactoryName(String oldFactoryName) { this.oldFactoryName = oldFactoryName; }
    public String getNewFactoryName() { return newFactoryName; }
    public void setNewFactoryName(String newFactoryName) { this.newFactoryName = newFactoryName; }
    public String getOldOnlineOrderNo() { return oldOnlineOrderNo; }
    public void setOldOnlineOrderNo(String oldOnlineOrderNo) { this.oldOnlineOrderNo = oldOnlineOrderNo; }
    public String getNewOnlineOrderNo() { return newOnlineOrderNo; }
    public void setNewOnlineOrderNo(String newOnlineOrderNo) { this.newOnlineOrderNo = newOnlineOrderNo; }
    public String getOldCustomerModel() { return oldCustomerModel; }
    public void setOldCustomerModel(String oldCustomerModel) { this.oldCustomerModel = oldCustomerModel; }
    public String getNewCustomerModel() { return newCustomerModel; }
    public void setNewCustomerModel(String newCustomerModel) { this.newCustomerModel = newCustomerModel; }
    public String getOldCustomerProductName() { return oldCustomerProductName; }
    public void setOldCustomerProductName(String oldCustomerProductName) { this.oldCustomerProductName = oldCustomerProductName; }
    public String getNewCustomerProductName() { return newCustomerProductName; }
    public void setNewCustomerProductName(String newCustomerProductName) { this.newCustomerProductName = newCustomerProductName; }
    public BigDecimal getOldOnlineQty() { return oldOnlineQty; }
    public void setOldOnlineQty(BigDecimal oldOnlineQty) { this.oldOnlineQty = oldOnlineQty; }
    public BigDecimal getNewOnlineQty() { return newOnlineQty; }
    public void setNewOnlineQty(BigDecimal newOnlineQty) { this.newOnlineQty = newOnlineQty; }
    public String getOldRowHash() { return oldRowHash; }
    public void setOldRowHash(String oldRowHash) { this.oldRowHash = oldRowHash; }
    public String getNewRowHash() { return newRowHash; }
    public void setNewRowHash(String newRowHash) { this.newRowHash = newRowHash; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
