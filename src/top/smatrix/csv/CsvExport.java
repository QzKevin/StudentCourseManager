package top.smatrix.csv;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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

    @Override
    public String toString(){
        return courseId + "," + courseName + "," + score;
    }
}

public class CsvExport {
    public static void main(String[] args) {
        String header = "学号,学生,年龄";
        Map<String ,Course> courses = new HashMap<>();
        courses.put("C01",new Course("C01","测试课程01",4.5));
        courses.put("C02",new Course("C02","测试课程02",4.5));
        courses.put("C03",new Course("C03","测试课程03",4.5));
        courses.put("C04",new Course("C04","测试课程04",4.5));

        Set<String> keySet = courses.keySet();
        for(String key : keySet){
            System.out.println(key);
            header = header + "," + courses.get(key).getCourseName();
        }
        System.out.println(header);
    }
}
