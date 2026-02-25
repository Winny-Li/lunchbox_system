package util;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import model.Order;

import java.io.FileOutputStream;
import java.util.List;

import org.apache.poi.ss.usermodel.*;

public class ExcelUtil {
	
	public static void exportOrders(List<Order> orders, String file) throws Exception {

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Orders");

        int rowNum = 0;
        for (Order o : orders) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(o.getOrderNo());
            row.createCell(1).setCellValue(o.getSummaryTotal());
        }

        FileOutputStream fos = new FileOutputStream(file);
        wb.write(fos);
        wb.close();
        fos.close();
    }
	
	public static void exportDailyReport(
	        List<Order> orders, String path, String date) throws Exception {

	    Workbook wb = new XSSFWorkbook();
	    Sheet sheet = wb.createSheet("日報表");

	    int rowNum = 0;
	    Row title = sheet.createRow(rowNum++);
	    title.createCell(0).setCellValue("日期：" + date);

	    Row header = sheet.createRow(rowNum++);
	    header.createCell(0).setCellValue("訂單編號");
	    header.createCell(1).setCellValue("金額");
	    header.createCell(2).setCellValue("時間");

	    int total = 0;
	    for (Order o : orders) {
	        Row r = sheet.createRow(rowNum++);
	        r.createCell(0).setCellValue(o.getOrderNo());
	        r.createCell(1).setCellValue(o.getSummaryTotal());
	        r.createCell(2).setCellValue(o.getCreatedAt().toString());
	        total += o.getSummaryTotal();
	    }

	    Row summary = sheet.createRow(rowNum + 1);
	    summary.createCell(0).setCellValue("訂單數：" + orders.size());
	    summary.createCell(1).setCellValue("總營業額：" + total);

	    wb.write(new FileOutputStream(path));
	    wb.close();
	}

}
