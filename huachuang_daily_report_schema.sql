-- 华创日报表 MySQL 表结构
-- 设计重点：
-- 1. 上线数据每次按同一上线日期全量导入，新批次成为当前有效批次。
-- 2. 导入层保留历史批次与差异记录，列表默认展示当前有效批次明细。
-- 3. 已生成的日报/月报明细采用静态快照，后续重新导入不会影响已生成报表。

SET NAMES utf8mb4;

CREATE TABLE hc_online_import_batch (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  import_no VARCHAR(64) NOT NULL COMMENT '导入编号',
  source_type VARCHAR(20) NOT NULL COMMENT '数据来源：FOTON福田/JIEFANG解放',
  import_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '导入日期',
  imported_by BIGINT UNSIGNED DEFAULT NULL COMMENT '导入人ID',
  imported_by_name VARCHAR(100) DEFAULT NULL COMMENT '导入人名称',
  total_count INT NOT NULL DEFAULT 0 COMMENT '本批次导入条数',
  previous_batch_id BIGINT UNSIGNED DEFAULT NULL COMMENT '上一有效批次ID',
  previous_total_count INT DEFAULT NULL COMMENT '上一有效批次条数',
  diff_status VARCHAR(20) NOT NULL DEFAULT 'NONE' COMMENT '差异状态：NONE/INCREASED/CHANGED/INVALID',
  is_current TINYINT NOT NULL DEFAULT 1 COMMENT '是否当前有效批次：1是，0否',
  status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS' COMMENT '批次状态：SUCCESS/FAILED/INVALID',
  remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_online_import_no (import_no),
  KEY idx_online_import_current (source_type, online_date, is_current),
  KEY idx_online_import_date (import_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上线数据导入批次';

CREATE TABLE hc_foton_online_import_detail (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  batch_id BIGINT UNSIGNED NOT NULL COMMENT '导入批次ID',
  import_no VARCHAR(64) NOT NULL COMMENT '导入编号',
  online_date DATE NOT NULL COMMENT '上线日期',
  order_type VARCHAR(50) DEFAULT NULL COMMENT '订单类型',
  customer_name VARCHAR(200) DEFAULT NULL COMMENT '客户名称',
  factory_name VARCHAR(100) DEFAULT NULL COMMENT '工厂',
  online_order_no VARCHAR(100) DEFAULT NULL COMMENT '上线单号',
  customer_model VARCHAR(100) DEFAULT NULL COMMENT '客户产品编码',
  customer_product_name VARCHAR(200) DEFAULT NULL COMMENT '客户产品名称',
  online_qty DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '上线数量',
  row_no INT DEFAULT NULL COMMENT 'Excel行号',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_foton_online_batch (batch_id),
  KEY idx_foton_online_date (online_date),
  KEY idx_foton_online_order (online_order_no),
  KEY idx_foton_online_product (customer_model)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上线数据导入明细';

CREATE TABLE hc_online_settlement_sales_detail (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  daily_report_id BIGINT UNSIGNED DEFAULT NULL COMMENT '销量日报表主键ID，生成日报后回填或关联',
  settlement_method VARCHAR(20) NOT NULL DEFAULT '上线结算' COMMENT '结算方式',
  order_type VARCHAR(50) DEFAULT NULL COMMENT '订单类型',
  customer_name VARCHAR(200) DEFAULT NULL COMMENT '客户名称',
  factory_name VARCHAR(100) DEFAULT NULL COMMENT '工厂',
  online_date DATE NOT NULL COMMENT '上线日期',
  online_order_no VARCHAR(100) DEFAULT NULL COMMENT '上线单号',
  customer_model VARCHAR(100) DEFAULT NULL COMMENT '客户产品编码',
  customer_product_name VARCHAR(200) DEFAULT NULL COMMENT '客户产品名称',
  online_qty DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '上线数量',
  converted_qty DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '折算数量',
  unit_price DECIMAL(18,6) NOT NULL DEFAULT 0 COMMENT '单价',
  amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '金额',
  product_type VARCHAR(50) DEFAULT NULL COMMENT '产品类型',
  daily_product_category VARCHAR(50) DEFAULT NULL COMMENT '日报产品类别',
  import_no VARCHAR(64) DEFAULT NULL COMMENT '导入编号',
  import_date DATETIME DEFAULT NULL COMMENT '导入日期',
  imported_by_name VARCHAR(100) DEFAULT NULL COMMENT '导入人',
  source_type VARCHAR(20) DEFAULT NULL COMMENT '上线数据来源：FOTON福田/JIEFANG解放/其他客户',
  online_import_batch_id BIGINT UNSIGNED DEFAULT NULL COMMENT '上线数据导入批次ID',
  online_import_detail_id BIGINT UNSIGNED DEFAULT NULL COMMENT '上线数据导入明细ID',
  price_source VARCHAR(50) DEFAULT NULL COMMENT '价格来源',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_online_sales_report (daily_report_id),
  KEY idx_online_sales_date (online_date),
  KEY idx_online_sales_customer (customer_name),
  KEY idx_online_sales_order (online_order_no),
  KEY idx_online_sales_product (customer_model),
  KEY idx_online_sales_import (import_no),
  KEY idx_online_sales_source (source_type, online_import_batch_id, online_import_detail_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上线结算客户销量明细表';

CREATE TABLE hc_stockin_settlement_sales_detail (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  daily_report_id BIGINT UNSIGNED DEFAULT NULL COMMENT '销量日报表主键ID，生成日报后回填或关联',
  settlement_method VARCHAR(20) NOT NULL DEFAULT '入库结算' COMMENT '结算方式',
  order_type VARCHAR(50) DEFAULT NULL COMMENT '订单类型',
  customer_name VARCHAR(200) DEFAULT NULL COMMENT '客户名称',
  factory_name VARCHAR(100) DEFAULT NULL COMMENT '工厂',
  business_date DATE NOT NULL COMMENT '发货/退货日期',
  business_no VARCHAR(100) DEFAULT NULL COMMENT '发货/退货单号',
  customer_model VARCHAR(100) DEFAULT NULL COMMENT '客户产品编码',
  customer_product_name VARCHAR(200) DEFAULT NULL COMMENT '客户产品名称',
  business_qty DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '发货/退货数量',
  converted_qty DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '折算数量',
  unit_price DECIMAL(18,6) NOT NULL DEFAULT 0 COMMENT '单价',
  amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '金额',
  product_type VARCHAR(50) DEFAULT NULL COMMENT '产品类型',
  daily_product_category VARCHAR(50) DEFAULT NULL COMMENT '日报产品类别',
  business_type VARCHAR(20) DEFAULT NULL COMMENT '业务类型：DELIVERY发货/RETURN退货',
  source_detail_id VARCHAR(64) DEFAULT NULL COMMENT '来源发货/退货明细ID',
  price_source VARCHAR(50) DEFAULT NULL COMMENT '价格来源',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_stockin_sales_report (daily_report_id),
  KEY idx_stockin_sales_date (business_date),
  KEY idx_stockin_sales_customer (customer_name),
  KEY idx_stockin_sales_order (business_no),
  KEY idx_stockin_sales_product (customer_model),
  KEY idx_stockin_sales_source (business_type, source_detail_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库结算客户销量明细表';

CREATE TABLE hc_sales_report (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  report_type VARCHAR(20) NOT NULL COMMENT '报表类型：DAILY日报/MONTHLY月报',
  report_year INT NOT NULL COMMENT '报表年份',
  report_month INT NOT NULL COMMENT '报表月份',
  report_day INT DEFAULT NULL COMMENT '报表日期，月报为空',
  period_start DATE NOT NULL COMMENT '统计开始日期',
  period_end DATE NOT NULL COMMENT '统计结束日期',
  report_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS' COMMENT '报表状态：SUCCESS/FAILED',
  calc_batch_no VARCHAR(64) NOT NULL COMMENT '计算批次号',
  source_data_time DATETIME NOT NULL COMMENT '取数时间，表示基于当时明细数据生成静态报表',
  remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_sales_report_period (report_type, period_start, period_end),
  KEY idx_sales_report_ymd (report_year, report_month, report_day),
  KEY idx_sales_report_batch (calc_batch_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销量日报/月报主表';

CREATE TABLE hc_sales_report_item (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  sales_report_id BIGINT UNSIGNED NOT NULL COMMENT '销量日报/月报主表ID',
  report_type VARCHAR(20) NOT NULL COMMENT '报表类型：DAILY日报/MONTHLY月报',
  statistic_period VARCHAR(20) NOT NULL COMMENT '统计周期：日报YYYY-MM-DD，月报YYYY-MM',
  period_start DATE NOT NULL COMMENT '统计开始日期',
  period_end DATE NOT NULL COMMENT '统计结束日期',
  item_name VARCHAR(100) NOT NULL COMMENT '项目名称：销量（控制器）/销售额（控制器）等',
  metric_type VARCHAR(30) NOT NULL COMMENT '指标类型：SALES_QTY销量/SALES_AMOUNT销售额',
  daily_product_category VARCHAR(50) NOT NULL COMMENT '日报产品类别：控制器/高压线束/合计',
  metric_value DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '指标值',
  source_detail_count INT NOT NULL DEFAULT 0 COMMENT '参与汇总的明细条数',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_sales_report_item (sales_report_id, statistic_period, metric_type, daily_product_category),
  KEY idx_sales_report_item_period (report_type, statistic_period),
  KEY idx_sales_report_item_category (daily_product_category),
  KEY idx_sales_report_item_metric (metric_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销量日报/月报静态汇总明细表';

CREATE TABLE hc_sales_report_calc_log (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  sales_report_id BIGINT UNSIGNED DEFAULT NULL COMMENT '销量日报/月报主表ID',
  report_type VARCHAR(20) NOT NULL COMMENT '报表类型：DAILY/MONTHLY',
  period_start DATE NOT NULL COMMENT '统计开始日期',
  period_end DATE NOT NULL COMMENT '统计结束日期',
  calc_batch_no VARCHAR(64) NOT NULL COMMENT '计算批次号',
  result_status VARCHAR(20) NOT NULL COMMENT '执行结果：SUCCESS/FAILED',
  error_message VARCHAR(1000) DEFAULT NULL COMMENT '失败原因',
  started_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
  finished_at DATETIME DEFAULT NULL COMMENT '结束时间',
  PRIMARY KEY (id),
  KEY idx_sales_report_calc_period (report_type, period_start, period_end),
  KEY idx_sales_report_calc_batch (calc_batch_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销量日报/月报定时计算日志';
