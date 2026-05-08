package com.warehouse.course.job;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

@Component
public class HcSalesReportJob implements Job {
    private static final Logger log = LoggerFactory.getLogger(HcSalesReportJob.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        Date fireTime = context.getFireTime();
        log.info("执行华创销量日报/月报定时任务的时间为: {}", fireTime);
    }

    /**
     * 每天凌晨1点生成昨日销量日报，并刷新当月销量月报。
     */
    @Scheduled(cron = "0 0 1 * * ?")
    private void buildSalesReport() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);
        Date reportDate = calendar.getTime();
        buildDailyReport(reportDate);
        buildMonthlyReport(reportDate);
    }

    @Transactional
    public void buildDailyReport(Date reportDate) {
        String day = new SimpleDateFormat("yyyy-MM-dd").format(reportDate);
        String batchNo = "DAILY-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        Long logId = insertCalcLog("DAILY", day, day, batchNo);
        try {
            // 日报按单日统计，生成前先删除同周期旧静态数据，保证重复执行结果一致。
            deleteOldReport("DAILY", day, day);
            Long reportId = insertReport("DAILY", day, day, batchNo);
            refreshProductCategory(day, day);
            insertReportItems(reportId, "DAILY", day, day);
            updateCalcLogSuccess(logId, reportId);
        } catch (Exception e) {
            updateCalcLogFail(logId, e);
            throw e;
        }
    }

    @Transactional
    public void buildMonthlyReport(Date anyDayInMonth) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(anyDayInMonth);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        String startDate = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        String endDate = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
        String batchNo = "MONTHLY-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        Long logId = insertCalcLog("MONTHLY", startDate, endDate, batchNo);
        try {
            // 月报和日报共用汇总项表，区别在report_type和statistic_period。
            deleteOldReport("MONTHLY", startDate, endDate);
            Long reportId = insertReport("MONTHLY", startDate, endDate, batchNo);
            refreshProductCategory(startDate, endDate);
            insertReportItems(reportId, "MONTHLY", startDate, endDate);
            updateCalcLogSuccess(logId, reportId);
        } catch (Exception e) {
            updateCalcLogFail(logId, e);
            throw e;
        }
    }

    private void refreshProductCategory(String startDate, String endDate) {
        // 根据客户产品编码匹配华创产品编码，并按需求规则刷新产品类型和日报产品类别。
        String onlineSql =
                "update hc_online_settlement_sales_detail s " +
                "left join oms_customer_model_material r on s.customer_model = r.customer_model and r.is_delete = '1' " +
                "left join wms_material_category m on r.material_id = m.material_id " +
                "set s.product_type = case " +
                "when m.parameters = '产成品' and m.product_third in ('集成控制器','整车控制器','高压线束','插座') then m.product_third " +
                "when m.parameters = '产成品' and m.product_third = '其他' and (m.material_name like '%滤波器%' or m.material_name like '%车载充电机%' or m.material_name like '%电机控制器%' or m.material_name like '%电机%' or m.material_name like '%电动机%' or m.material_name like '%动力总成%' or m.material_name like '%驱动电机%') then '集成控制器' " +
                "else '其他' end, " +
                "s.daily_product_category = case " +
                "when m.parameters = '产成品' and (m.product_third in ('集成控制器','整车控制器') or (m.product_third = '其他' and (m.material_name like '%滤波器%' or m.material_name like '%车载充电机%' or m.material_name like '%电机控制器%' or m.material_name like '%电机%' or m.material_name like '%电动机%' or m.material_name like '%动力总成%' or m.material_name like '%驱动电机%'))) then '控制器' " +
                "when m.parameters = '产成品' and m.product_third in ('高压线束','插座') then '高压线束' " +
                "else '其他' end " +
                "where s.online_date between ? and ?";
        jdbcTemplate.update(onlineSql, startDate, endDate);

        String stockinSql =
                "update hc_stockin_settlement_sales_detail s " +
                "left join oms_customer_model_material r on s.customer_model = r.customer_model and r.is_delete = '1' " +
                "left join wms_material_category m on r.material_id = m.material_id " +
                "set s.product_type = case " +
                "when m.parameters = '产成品' and m.product_third in ('集成控制器','整车控制器','高压线束','插座') then m.product_third " +
                "when m.parameters = '产成品' and m.product_third = '其他' and (m.material_name like '%滤波器%' or m.material_name like '%车载充电机%' or m.material_name like '%电机控制器%' or m.material_name like '%电机%' or m.material_name like '%电动机%' or m.material_name like '%动力总成%' or m.material_name like '%驱动电机%') then '集成控制器' " +
                "else '其他' end, " +
                "s.daily_product_category = case " +
                "when m.parameters = '产成品' and (m.product_third in ('集成控制器','整车控制器') or (m.product_third = '其他' and (m.material_name like '%滤波器%' or m.material_name like '%车载充电机%' or m.material_name like '%电机控制器%' or m.material_name like '%电机%' or m.material_name like '%电动机%' or m.material_name like '%动力总成%' or m.material_name like '%驱动电机%'))) then '控制器' " +
                "when m.parameters = '产成品' and m.product_third in ('高压线束','插座') then '高压线束' " +
                "else '其他' end " +
                "where s.business_date between ? and ?";
        jdbcTemplate.update(stockinSql, startDate, endDate);
    }

    private void insertReportItems(Long reportId, String reportType, String startDate, String endDate) {
        // 先分别生成控制器、高压线束的销量和销售额，再额外生成销售额合计行；月报直接按月份聚合，避免唯一键重复。
        String periodExpr = "DAILY".equals(reportType) ? "date_format(statistic_date, '%Y-%m-%d')" : "date_format(statistic_date, '%Y-%m')";
        String qtySql =
                "insert into hc_sales_report_item " +
                "(sales_report_id, report_type, statistic_period, period_start, period_end, item_name, metric_type, daily_product_category, metric_value, source_detail_count, created_at) " +
                "select ?, ?, " + periodExpr + ", ?, ?, concat('销量（', daily_product_category, '）'), 'SALES_QTY', daily_product_category, sum(converted_qty), count(1), now() " +
                "from (" +
                "select online_date statistic_date, daily_product_category, converted_qty, amount from hc_online_settlement_sales_detail where online_date between ? and ? " +
                "union all select business_date statistic_date, daily_product_category, converted_qty, amount from hc_stockin_settlement_sales_detail where business_date between ? and ? " +
                ") a where daily_product_category in ('控制器','高压线束') group by " + periodExpr + ", daily_product_category";
        jdbcTemplate.update(qtySql, reportId, reportType, startDate, endDate, startDate, endDate, startDate, endDate);

        String amountSql =
                "insert into hc_sales_report_item " +
                "(sales_report_id, report_type, statistic_period, period_start, period_end, item_name, metric_type, daily_product_category, metric_value, source_detail_count, created_at) " +
                "select ?, ?, " + periodExpr + ", ?, ?, concat('销售额（', daily_product_category, '）'), 'SALES_AMOUNT', daily_product_category, sum(amount), count(1), now() " +
                "from (" +
                "select online_date statistic_date, daily_product_category, converted_qty, amount from hc_online_settlement_sales_detail where online_date between ? and ? " +
                "union all select business_date statistic_date, daily_product_category, converted_qty, amount from hc_stockin_settlement_sales_detail where business_date between ? and ? " +
                ") b where daily_product_category in ('控制器','高压线束') group by " + periodExpr + ", daily_product_category";
        jdbcTemplate.update(amountSql, reportId, reportType, startDate, endDate, startDate, endDate, startDate, endDate);

        String totalAmountSql =
                "insert into hc_sales_report_item " +
                "(sales_report_id, report_type, statistic_period, period_start, period_end, item_name, metric_type, daily_product_category, metric_value, source_detail_count, created_at) " +
                "select ?, ?, " + periodExpr + ", ?, ?, '销售额（控制器+高压线束）', 'SALES_AMOUNT', '合计', sum(amount), count(1), now() " +
                "from (" +
                "select online_date statistic_date, daily_product_category, converted_qty, amount from hc_online_settlement_sales_detail where online_date between ? and ? " +
                "union all select business_date statistic_date, daily_product_category, converted_qty, amount from hc_stockin_settlement_sales_detail where business_date between ? and ? " +
                ") c where daily_product_category in ('控制器','高压线束') group by " + periodExpr;
        jdbcTemplate.update(totalAmountSql, reportId, reportType, startDate, endDate, startDate, endDate, startDate, endDate);
    }

    private Long insertReport(String reportType, String startDate, String endDate, String batchNo) {
        String sql = "insert into hc_sales_report(report_type, report_year, report_month, report_day, period_start, period_end, calc_batch_no, source_data_time, created_at) " +
                "values(?, year(?), month(?), case when ? = 'DAILY' then day(?) else null end, ?, ?, ?, now(), now())";
        jdbcTemplate.update(sql, reportType, startDate, startDate, reportType, startDate, startDate, endDate, batchNo);
        return jdbcTemplate.queryForObject("select last_insert_id()", Long.class);
    }

    private void deleteOldReport(String reportType, String startDate, String endDate) {
        jdbcTemplate.update("delete i from hc_sales_report_item i inner join hc_sales_report r on i.sales_report_id = r.id where r.report_type = ? and r.period_start = ? and r.period_end = ?", reportType, startDate, endDate);
        jdbcTemplate.update("delete from hc_sales_report where report_type = ? and period_start = ? and period_end = ?", reportType, startDate, endDate);
    }

    private Long insertCalcLog(String reportType, String startDate, String endDate, String batchNo) {
        jdbcTemplate.update("insert into hc_sales_report_calc_log(report_type, period_start, period_end, calc_batch_no, result_status, started_at) values(?, ?, ?, ?, 'RUNNING', now())",
                reportType, startDate, endDate, batchNo);
        return jdbcTemplate.queryForObject("select last_insert_id()", Long.class);
    }

    private void updateCalcLogSuccess(Long logId, Long reportId) {
        jdbcTemplate.update("update hc_sales_report_calc_log set sales_report_id = ?, result_status = 'SUCCESS', finished_at = now() where id = ?", reportId, logId);
    }

    private void updateCalcLogFail(Long logId, Exception e) {
        String message = e.getMessage() == null ? e.toString() : e.getMessage();
        if (message.length() > 1000) {
            message = message.substring(0, 1000);
        }
        jdbcTemplate.update("update hc_sales_report_calc_log set result_status = 'FAILED', error_message = ?, finished_at = now() where id = ?", message, logId);
        log.error("生成华创销量日报/月报失败", e);
    }
}
