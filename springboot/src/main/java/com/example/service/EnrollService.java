package com.example.service;

import com.example.entity.Activity;
import com.example.entity.Enroll;
import com.example.exception.CustomException;
import com.example.mapper.ActivityMapper;
import com.example.mapper.EnrollMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;

/**
 * 业务层方法
 */
@Service
public class EnrollService {

    @Resource
    private EnrollMapper enrollMapper;
    @ Resource
    private ActivityMapper activityMapper;

    public void add(Enroll enroll) {
        //查询是否已报名
        Enroll enroll1 = enrollMapper.selectByUserIdAndActivityId(enroll.getUserId(), enroll.getActivityId());
        if (enroll1 != null) {
            throw new CustomException( "500","已报名过该活动");
        }
        enroll.setTime(java.time.LocalDateTime.now());
        enroll.setStatus("待审核");
        enrollMapper.insert(enroll);
    }

    @Transactional
    public void updateById(Enroll enroll) {
        if (enroll.getStatus().equals("审核通过")) {
            Integer activityId = enroll.getActivityId();
            Activity activity = activityMapper.selectById(activityId);
            activity.setNum(activity.getNum() + 1);
            activityMapper.updateById(activity);
        }
        enrollMapper.updateById(enroll);
    }

    public void deleteById(Integer id) {
        enrollMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            enrollMapper.deleteById(id);
        }
    }

    public Enroll selectById(Integer id) {
        return enrollMapper.selectById(id);
    }

    public List<Enroll> selectAll(Enroll enroll) {
        return enrollMapper.selectAll(enroll);
    }

    public PageInfo<Enroll> selectPage(Enroll enroll, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Enroll> list = enrollMapper.selectAll(enroll);
        return PageInfo.of(list);
    }

    /**
     * 根据用户ID和活动ID查询报名记录
     */
    public Enroll selectByUserIdAndActivityId(Integer userId, Integer activityId) {
        return enrollMapper.selectByUserIdAndActivityId(userId, activityId);
    }

    /**
     * 导出活动报名名单为Excel
     */
    public void exportExcel(HttpServletResponse response, Integer activityId) throws Exception {
        // 查询活动信息
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new CustomException("500", "活动不存在");
        }
        
        // 查询该活动的报名记录
        Enroll enroll = new Enroll();
        enroll.setActivityId(activityId);
        List<Enroll> enrollList = enrollMapper.selectAll(enroll);
        
        // 创建Excel工作簿
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet(activity.getName() + "报名名单");
        
        // 创建表头
        XSSFRow headerRow = sheet.createRow(0);
        String[] headers = {"序号", "活动名称", "用户名称", "姓名", "联系方式", "报名时间", "审核状态", "审核原因"};
        for (int i = 0; i < headers.length; i++) {
            XSSFCell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            // 设置表头样式
            XSSFCellStyle style = workbook.createCellStyle();
            style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            XSSFFont font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }
        
        // 填充数据
        for (int i = 0; i < enrollList.size(); i++) {
            Enroll e = enrollList.get(i);
            XSSFRow row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(i + 1);
            row.createCell(1).setCellValue(e.getActivityName());
            row.createCell(2).setCellValue(e.getUserName());
            row.createCell(3).setCellValue(e.getName());
            row.createCell(4).setCellValue(e.getPhone());
            row.createCell(5).setCellValue(e.getTime());
            row.createCell(6).setCellValue(e.getStatus());
            row.createCell(7).setCellValue(e.getReason() != null ? e.getReason() : "");
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(activity.getName() + "报名名单.xlsx", "UTF-8"));
        
        // 输出Excel文件
        OutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        outputStream.flush();
        outputStream.close();
        workbook.close();
    }

}
