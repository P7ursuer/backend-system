package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.WorkOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkOrderMapper {

    @Select("<script>" +
            "SELECT * FROM work_order WHERE 1 = 1" +
            "<if test='type != null and type != \"\"'> AND type = #{type}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "<if test='title != null and title != \"\"'> AND title LIKE CONCAT('%', #{title}, '%')</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<WorkOrder> selectPage(@Param("type") String type, @Param("status") String status,
                               @Param("title") String title, @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM work_order WHERE 1 = 1" +
            "<if test='type != null and type != \"\"'> AND type = #{type}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "<if test='title != null and title != \"\"'> AND title LIKE CONCAT('%', #{title}, '%')</if>" +
            "</script>")
    long count(@Param("type") String type, @Param("status") String status, @Param("title") String title);

    @Select("SELECT * FROM work_order WHERE id = #{id}")
    WorkOrder findById(Long id);

    @Insert("INSERT INTO work_order (order_no, type, title, content, status, applicant) " +
            "VALUES (#{orderNo}, #{type}, #{title}, #{content}, #{status}, #{applicant})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WorkOrder order);

    @Update("UPDATE work_order SET status = #{status}, assignee = #{assignee} WHERE id = #{id}")
    int handle(@Param("id") Long id, @Param("status") String status, @Param("assignee") String assignee);
}
