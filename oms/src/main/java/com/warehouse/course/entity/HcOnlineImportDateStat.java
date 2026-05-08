package com.warehouse.course.entity;

import java.util.Date;

public class HcOnlineImportDateStat {
    private Long id;
    private Long batchId;
    private String importNo;
    private String sourceType;
    private Date onlineDate;
    private Integer totalCount;
    private Long previousBatchId;
    private Integer previousTotalCount;
    private Integer isCurrent;
    private String checkStatus;
    private Date createdAt;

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

    public Date getOnlineDate() {
        return onlineDate;
    }

    public void setOnlineDate(Date onlineDate) {
        this.onlineDate = onlineDate;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Long getPreviousBatchId() {
        return previousBatchId;
    }

    public void setPreviousBatchId(Long previousBatchId) {
        this.previousBatchId = previousBatchId;
    }

    public Integer getPreviousTotalCount() {
        return previousTotalCount;
    }

    public void setPreviousTotalCount(Integer previousTotalCount) {
        this.previousTotalCount = previousTotalCount;
    }

    public Integer getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Integer isCurrent) {
        this.isCurrent = isCurrent;
    }

    public String getCheckStatus() {
        return checkStatus;
    }

    public void setCheckStatus(String checkStatus) {
        this.checkStatus = checkStatus == null ? null : checkStatus.trim();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
