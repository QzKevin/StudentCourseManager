package top.smatrix.scm;

public class StudentCourseManager {
    // 自定义异常处理
    class DataNotFoundError extends Exception{
        public DataNotFoundError (String message){
            super(message);
        }
    }

    class DataInoutError extends  Exception{
        public DataInoutError (String message){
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
    }

    class Course{
        private  final String courseId;
        private String courseName;
        private int score;

        public Course(String courseId,String courseName,int score){
            this.courseId = courseId;
            this.courseName = courseName;
            this.score = score;
        }

        public String getCourseId(){return courseId;};
        public String getCourseName(){return courseName;};
        public void setCourseName(String courseName){this.courseName = courseName;};
        public int getScore(){return score;};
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

        public double getScore(){return score;};
        public void setScore(double score) {this.score = score;};
    }
}
