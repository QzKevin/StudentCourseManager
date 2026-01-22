package top.smatrix.scm;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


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
    public String getStudentId(){return studentId;};
    public String getName(){return name;};
    public void setName(String name){this.name = name;};
    public int getAge(){return age;};
    public void setAge(int age){this.age = age;};

//    重载一下toString方法测试用
    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                '}';
    }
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

    public String getCourseId(){return courseId;};
    public String getCourseName(){return courseName;};
    public void setCourseName(String courseName){this.courseName = courseName;};
    public double getScore(){return score;};
    public void setScore(int score){this.score= score;};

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

    public String getStudentId(){return studentId;};
    public String getCourseId(){return courseId;};
    public double getScore(){return score;};
    public void setScore(double score) {this.score = score;};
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

    public void updateScore(String studentId, String courseId, double newScore) throws DataNotFoundError,DataInputError{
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
}


public class StudentCourseManager {
    public static void main(String[] args) {

    }
}
