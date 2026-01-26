package top.smatrix.csv;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * 极简版CSV导出示例
 */
public class SimpleCsvExport {
    public static void main(String[] args) {
        // 1. 定义CSV文件路径
        String csvFilePath = "simple_export.csv";

        // 2. 准备数据（表头 + 内容）
        String header = "姓名,年龄,城市,备注";
        String row1 = "张三,25,北京,普通用户";
        String row2 = "李四,30,上海,\"备注里有,逗号\""; // 包含逗号的字段用双引号包裹
        String row3 = "王五,28,广州,\"备注有\"\"双引号\"\"\""; // 双引号转义为两个

        // 3. 把所有行放到数组里
        String[] allLines = {header, row1, row2, row3};

        // 4. 核心：写入文件
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(csvFilePath),StandardCharsets.UTF_8))) {

            // 逐行写入
            for (String line : allLines) {
                writer.write(line);
                writer.newLine(); // 换行
            }

            System.out.println("CSV导出成功！文件路径：" + csvFilePath);
        } catch (Exception e) {
            System.out.println("导出失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}