package top.smatrix.scm;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;


// 自定义异常处理
class DataNotFoundError extends Exception{
    public DataNotFoundError (String message){
        super(message);
    }
}

class DataInputError extends  Exception{
    public DataInputError (String message){
        super(message);
    }
}

// 学生、课程、成绩类
class Student{
    private final String studentId;
    private String name;
    private  int age;

    public Student(String studentId,String name,int age){
        this.studentId = studentId;
        this.name = name;
        this.age = age;
    }

    // 配置和获取用方法
    public String getStudentId(){return studentId;}
    public String getName(){return name;}
    public void setName(String name){this.name = name;}
    public int getAge(){return age;}
    public void setAge(int age){this.age = age;}

//    重载一下toString方法测试用
//    @Override
//    public String toString() {
//        return "Student{" +
//                "studentId='" + studentId + '\'' +
//                ", name='" + name + '\'' +
//                ", age=" + age +
//                '}';
//    }
}

class Course{
    private  final String courseId;
    private String courseName;
    private double score;

    public Course(String courseId,String courseName,double score){
        this.courseId = courseId;
        this.courseName = courseName;
        this.score = score;
    }

    public String getCourseId(){return courseId;}
    public String getCourseName(){return courseName;}
    public void setCourseName(String courseName){this.courseName = courseName;}
    public double getScore(){return score;}
    public void setScore(int score){this.score= score;}

}

class Score{
    private final String studentId;
    private final String courseId;
    private double score;

    public Score(String studentId,String courseId,double score){
        this.studentId = studentId;
        this.courseId = courseId;
        this.score = score;
    }

    public String getStudentId(){return studentId;}
    public String getCourseId(){return courseId;}
    public double getScore(){return score;}
    public void setScore(double score) {this.score = score;}
}

// 管理系统核心功能类
class Manager{
    // 创建表
    private final Map<String,Student> students = new HashMap<>();
    private final Map<String,Course> courses = new HashMap<>();
    // 用于存储成绩信息的动态数组
    private final List<Score> scores = new ArrayList<>();
    private static final String DATA_FILE = "data.txt";

    // 加载数据
    public void loadData(){
        File f = new File(DATA_FILE);
        if(!f.exists()){
            System.out.println("未查找到数据！");
            return ;
        }
        try(BufferedReader bf = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))){
            String line;
            String stage = null;
            while ((line = bf.readLine()) != null) {
                line = line.trim();
                if(line.isEmpty()){
                    continue;
                }
                // 通过识别标识符实现对不同类型数据的读取
                if(line.startsWith("[") && line.endsWith("]")){
                    stage = line;
                    continue;
                }
                // 以逗号为标志分割数据
                String[] dataParts = line.split(",");
                switch (stage){
                    case "[STUDENT]" ->{
                        if(dataParts.length == 3){
                            // String不能强转为int啊
                            students.put(dataParts[0],new Student(dataParts[0],dataParts[1],Integer.parseInt(dataParts[2])));
                        }
                    }
                    case "[COURSE]" ->{
                        if(dataParts.length == 3){
                            courses.put(dataParts[0],new Course(dataParts[0],dataParts[1],Double.parseDouble(dataParts[2])));
                        }
                    }
                    case "[SCORE]" ->{
                        if(dataParts.length == 3){
                            scores.add(new Score(dataParts[0],dataParts[1],Double.parseDouble(dataParts[2])));
                        }
                    }

                }

            }
            System.out.println("数据加载成功！");
        }catch (Exception e){
            System.out.println("加载数据失败！" + e.getMessage());
        }
    }

    // 保存数据
    public void saveData(){
        try(BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(DATA_FILE),StandardCharsets.UTF_8))){
            bw.write("[STUDENT]\n");
            for(Student stu : students.values()){
                bw.write(stu.getStudentId() + "," + stu.getName() + "," + stu.getAge() + "\n");
            }
            bw.write("[COURSE]\n");
            for(Course c : courses.values()){
                bw.write(c.getCourseId() + "," + c.getCourseName() + "," + c.getScore() + "\n");
            }
            bw.write("[SCORE]\n");
            for(Score s : scores){
                bw.write(s.getStudentId() + "," + s.getCourseId() + "," + s.getScore() + "\n");
            }
            System.out.println("数据保存成功！");
        } catch (Exception e) {
            System.out.println("数据保存失败！" + e.getMessage());
        }
    }

    // 学生类增删改查
    public void addStudent(String studentId, String name, int age) throws DataInputError {
        if (students.containsKey(studentId)) {
            throw new DataInputError("学生ID " + studentId + " 已存在");
        }
        if (name == null || name.isEmpty() || age < 0 || age > 100) {
            throw new DataInputError("姓名不能为空，年龄需在0-100之间");
        }
        students.put(studentId, new Student(studentId, name, age));
        System.out.println("学生 " + name + " 添加成功");
    }

    public void deleteStudent(String studentId) throws DataNotFoundError {
        if (!students.containsKey(studentId)) {
            throw new DataNotFoundError("未找到学生ID " + studentId);
        }
//        删除关联成绩
//        错误：在遍历时修改集合结构 == 寄！
//        for(Score score : scores){
//            if(score.getStudentId().equals(studentId)){
//                scores.remove(score);
//            }
//        }
        scores.removeIf(score -> score.getStudentId().equals(studentId));
        students.remove(studentId);
        System.out.println("学生ID " + studentId + " 及关联成绩已删除");
    }

    public void updateStudent(String studentId, String newName, Integer newAge) throws DataNotFoundError, DataInputError {
        Student stu = students.get(studentId);
        if (stu == null) {
            throw new DataNotFoundError("未找到学生ID " + studentId);
        }
        if (newName != null && !newName.isEmpty()) {
            stu.setName(newName);
        }
        if (newAge != null) {
            if (newAge < 0 || newAge > 100) {
                throw new DataInputError("年龄需在0-100之间");
            }
            stu.setAge(newAge);
        }
        System.out.println("学生ID " + studentId + " 信息更新成功");
    }

    public Student getStudent(String studentId) throws DataNotFoundError {
        Student stu = students.get(studentId);
        if (stu == null) {
            throw new DataNotFoundError("未找到学生ID " + studentId);
        }
        return stu;
    }

    // 课程类增删改查
    public void addCourse(String courseId, String courseName, double score) throws DataInputError {
        if (courses.containsKey(courseId)) {
            throw new DataInputError("课程ID " + courseId + " 已存在");
        }
        if (courseName == null || courseName.isEmpty() || score < 0 || score > 10.0) {
            throw new DataInputError("课程名称不能为空，学分需在0-10.0之间");
        }
        courses.put(courseId, new Course(courseId, courseName, score));
        System.out.println("课程 " + courseName + " 添加成功");
    }

    public void deleteCourse(String courseId) throws DataNotFoundError {
        if (!courses.containsKey(courseId)) {
            throw new DataNotFoundError("未找到课程ID " + courseId);
        }
        // 删除关联成绩
        scores.removeIf(score -> score.getCourseId().equals(courseId));
        courses.remove(courseId);
        System.out.println("课程ID " + courseId + " 及关联成绩已删除");
    }

    public void updateCourse(String courseId, String newName, Integer newCredit) throws DataNotFoundError, DataInputError {
        Course course = courses.get(courseId);
        if (course == null) {
            throw new DataNotFoundError("未找到课程ID " + courseId);
        }
        if (newName != null && !newName.isEmpty()) {
            course.setCourseName(newName);
        }
        if (newCredit != null) {
            if (newCredit < 0 || newCredit > 10.0) {
                throw new DataInputError("学分需在0-10.0之间");
            }
            course.setScore(newCredit);
        }
        System.out.println("课程ID " + courseId + " 信息更新成功");
    }

    public Course getCourse(String courseId) throws DataNotFoundError {
        Course course = courses.get(courseId);
        if (course == null) {
            throw new DataNotFoundError("未找到课程ID " + courseId);
        }
        return course;
    }

    // 成绩类增改查
    public void addScore(String studentId, String courseId, double score) throws DataInputError,DataNotFoundError{
        if(!students.containsKey(studentId)){
            throw new DataNotFoundError("未找到学生ID " + studentId);
        }
        if(!courses.containsKey(courseId)){
            throw new DataNotFoundError("未找到课程ID " + courseId);
        }
        if(score < 0 || score > 100){
            throw new DataInputError("成绩应当在0-100之间！");
        }
        // 查询是否重复
        for(Score s : scores){
            if(s.getStudentId().equals(studentId) && s.getCourseId().equals(courseId)){
                throw new DataInputError("该成绩条目已存在，请勿重复添加！");
            }
        }
        scores.add(new Score(studentId,courseId,score));
        System.out.println("学生：" + studentId + " 课程：" + courseId + " 成绩：" + score + " 添加成功！");
    }

    public void updateScore(String studentId, String courseId, double newScore) throws DataInputError{
        if(newScore < 0 || newScore > 100){
            throw new DataInputError("成绩应当在0-100之间！");
        }
        for(Score s : scores){
            if(s.getStudentId().equals(studentId) && s.getCourseId().equals(courseId)){
                s.setScore(newScore);
                System.out.println("学生：" + studentId + " 课程：" + courseId + " 成绩：" + newScore + " 修改成功！");
                return ;
            }
        }
    }

    public double getScore(String studentId, String courseId) throws DataNotFoundError{
        for(Score s : scores){
            if(s.getStudentId().equals(studentId) && s.getCourseId().equals(courseId)){
                return s.getScore();
            }
        }
        throw new DataNotFoundError("没有找到学生 " + studentId + " 课程 " + courseId + " 的成绩！");
    }

//    测试用
//    public Map<String, Student> getStudents() {
//        return students;
//    }
//
//    public Map<String, Course> getCourses() {
//        return courses;
//    }
//
//    public List<Score> getScores() {
//        return scores;
//    }

    // CSV导出
    public void exportCsv(String filename) throws DataNotFoundError{
        // 无学生信息处理
        if(students.isEmpty()){
            throw new DataNotFoundError("无学生信息！");
        }

        // 处理表头
        String header = "学号,姓名,年龄";
        Set<String> keySet = courses.keySet();
        for(String key : keySet){
            header = header + "," + courses.get(key).getCourseName();
        }

        // 构建数据
        List<String> dataString = new ArrayList<>();
        dataString.add(header);
        Set<String> studentKeySet = students.keySet();
        for (String sk : studentKeySet) {
            Student student = students.get(sk);
            String row = student.getStudentId() + "," + student.getName() + "," + student.getAge();
            for (String ck : keySet) {
                // 标记是否找到匹配的成绩
                boolean found = false;
                for (Score s : scores) {
                    if (s.getStudentId().equals(sk) && s.getCourseId().equals(ck)) {
                        row += "," + s.getScore();
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    row += ",";
                }
            }
            dataString.add(row);
        }

        // 创建CSV并写入数据
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(filename,StandardCharsets.UTF_8))){
            dataString.forEach(line ->
            {
                try {
                    bw.write(line);
                    bw.newLine();
                } catch (Exception e) {
                    System.out.println("数据写入失败！" + e.getMessage());
                }
            }
            );
        }catch (Exception e){
            System.out.println("导出失败！" + e.getMessage());
        }
        System.out.println("文件数据导出成功！");
    }
}

// 交互页面
public class StudentCourseManager {
    // 学生管理菜单
    private static void StudentMenu(Scanner sc,Manager manager) throws DataNotFoundError, DataInputError {
        System.out.println("=============学生管理=============");
        System.out.println("1.添加\n2.删除\n3.修改\n4.查询");
        System.out.print("请输入子功能编号：");
        String subChoice = sc.nextLine().trim();

        switch (subChoice){
            case "1" -> {
                System.out.print("学生ID：");
                String stuId = sc.nextLine().trim();
                System.out.print("姓名：");
                String name = sc.nextLine().trim();
                System.out.print("年龄：");
                int age = Integer.parseInt(sc.nextLine().trim());
                manager.addStudent(stuId, name, age);
            }
            case "2" -> {
                System.out.print("学生ID：");
                String stuId = sc.nextLine().trim();
                manager.deleteStudent(stuId);
            }
            case "3" -> {
                System.out.print("学生ID：");
                String stuId = sc.nextLine().trim();
                System.out.print("新姓名（不修改按回车）：");
                String newName = sc.nextLine().trim();
                System.out.print("新年龄（不修改按回车）：");
                String newAgeStr = sc.nextLine().trim();
                Integer newAge = newAgeStr.isEmpty() ? null : Integer.parseInt(newAgeStr);
                manager.updateStudent(stuId, newName.isEmpty() ? null : newName, newAge);
            }
            case "4" -> {
                System.out.print("学生ID：");
                String stuId = sc.nextLine().trim();
                Student stu = manager.getStudent(stuId);
                System.out.printf("ID：%s，姓名：%s，年龄：%d%n", stu.getStudentId(), stu.getName(), stu.getAge());
            }
            default -> System.out.println("无效的子功能编号");
        }
    }

    // 课程管理菜单
    private static void CourseMenu(Scanner sc, Manager manager) throws DataNotFoundError,DataInputError {
        System.out.println("=============课程管理=============");
        System.out.println("1.添加\n2.删除\n3.修改\n4.查询");
        System.out.print("请输入子功能编号：");
        String subChoice = sc.nextLine().trim();

        switch (subChoice) {
            case "1" -> {
                System.out.print("课程ID：");
                String courseId = sc.nextLine().trim();
                System.out.print("课程名称：");
                String courseName = sc.nextLine().trim();
                System.out.print("学分：");
                double score = Double.parseDouble(sc.nextLine().trim());
                manager.addCourse(courseId, courseName, score);
            }
            case "2" -> {
                System.out.print("课程ID：");
                String courseId = sc.nextLine().trim();
                manager.deleteCourse(courseId);
            }
            case "3" -> {
                System.out.print("课程ID：");
                String courseId = sc.nextLine().trim();
                System.out.print("新课程名称（不修改按回车）：");
                String newName = sc.nextLine().trim();
                System.out.print("新学分（不修改按回车）：");
                String newCreditStr = sc.nextLine().trim();
                Integer newCredit = newCreditStr.isEmpty() ? null : Integer.parseInt(newCreditStr);
                manager.updateCourse(courseId, newName.isEmpty() ? null : newName, newCredit);
            }
            case "4" -> {
                System.out.print("课程ID：");
                String courseId = sc.nextLine().trim();
                Course course = manager.getCourse(courseId);
                System.out.printf("ID：%s，名称：%s，学分：%.1f%n", course.getCourseId(), course.getCourseName(), course.getScore());
            }
            default -> System.out.println("无效的子功能编号");
        }
    }

    // 成绩管理菜单
    public static void ScoreMenu(Scanner sc, Manager manager) throws DataNotFoundError,DataInputError{
        System.out.println("=============成绩管理=============");
        System.out.println("1.添加\n2.修改\n3.查询");
        System.out.print("请输入子功能编号：");
        String subChoice = sc.nextLine().trim();

        switch (subChoice) {
            case "1" -> {
                System.out.print("学生ID：");
                String stuId = sc.nextLine().trim();
                System.out.print("课程ID：");
                String courseId = sc.nextLine().trim();
                System.out.print("成绩：");
                double score = Double.parseDouble(sc.nextLine().trim());
                manager.addScore(stuId, courseId, score);
            }
            case "2" -> {
                System.out.print("学生ID：");
                String stuId = sc.nextLine().trim();
                System.out.print("课程ID：");
                String courseId = sc.nextLine().trim();
                System.out.print("新成绩：");
                double newScore = Double.parseDouble(sc.nextLine().trim());
                manager.updateScore(stuId, courseId, newScore);
            }
            case "3" -> {
                System.out.print("学生ID：");
                String stuId = sc.nextLine().trim();
                System.out.print("课程ID：");
                String courseId = sc.nextLine().trim();
                double score = manager.getScore(stuId, courseId);
                System.out.printf("学生 %s - 课程 %s：%.1f分%n", stuId, courseId, score);
            }
            default -> System.out.println("无效的子功能编号");
        }
    }

    // 导出CSV功能菜单
    public static void CsvExportMenu(Scanner sc,Manager manager) throws DataInputError,DataNotFoundError{
        System.out.println("> 正在导出系统数据 <");
        System.out.println("请输入CSV文件名（默认students_info.csv）：");
        String filename = sc.nextLine().trim();
        if(filename.isEmpty()){
            filename = "students_info.csv";
        } else if(!filename.endsWith("csv")){
            filename = filename + ".csv";
        }
        manager.exportCsv(filename);
    }

    // 主程序
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        Manager manager = new Manager();
        manager.loadData();
        while(true){
            System.out.println("============学生管理系统============");
            System.out.println("1.学生管理\n2.课程管理\n3.成绩管理\n4.导出CSV\n5.保存数据\n6.退出");
            System.out.println("请选择功能：");
            String choice = sc.nextLine().trim();

            try {
                switch (choice){
                    case "1" -> StudentMenu(sc, manager);
                    case "2" -> CourseMenu(sc, manager);
                    case "3" -> ScoreMenu(sc , manager);
                    case "4" -> CsvExportMenu(sc , manager);
                    case "5" -> manager.saveData();
                    case "6" -> {
                        System.out.println("是否保存数据（Y/N）:");
                        String result = sc.nextLine().trim();
                        if(result.equals("Y") || result.equals("y")){
                            manager.saveData();
                        }
                        System.out.println("感谢您使用本系统！");
                        sc.close();
                        return;
                    }
                    default -> System.out.println("无效的功能编号，请重新输入");
                }
            }catch (NumberFormatException e){
                System.out.println("输入格式错误！请输入正确的数值类型");
            }catch (DataNotFoundError | DataInputError e){
                System.out.println("操作失败：" + e.getMessage());
            }catch (Exception e){
                System.out.println("未知错误：" +e.getMessage());
            }
        }
    }
}
