package com.example.learningcheckin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningcheckin.dto.StudentCourseDTO;
import com.example.learningcheckin.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {
    @Select("SELECT c.* FROM sys_course c " +
            "JOIN sys_course_student cs ON c.id = cs.course_id " +
            "WHERE cs.student_id = #{studentId}")
    List<Course> selectCoursesByStudentId(Long studentId);

    @Select("SELECT c.id, c.teacher_id, u.username as teacher_name, c.name, c.description, " +
            "c.semester, c.code, cs.join_time, c.create_time " +
            "FROM sys_course c " +
            "JOIN sys_course_student cs ON c.id = cs.course_id " +
            "LEFT JOIN sys_user u ON c.teacher_id = u.id " +
            "WHERE cs.student_id = #{studentId} " +
            "ORDER BY cs.join_time DESC")
    List<StudentCourseDTO> selectStudentCoursesWithDetails(@Param("studentId") Long studentId);
}
