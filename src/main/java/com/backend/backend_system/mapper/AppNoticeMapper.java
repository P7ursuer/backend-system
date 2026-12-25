package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.AppNotice;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AppNoticeMapper {

    @Insert("INSERT INTO app_notice (user_id, notice_type, title, content, related_no, read_flag) " +
            "VALUES (#{userId}, #{noticeType}, #{title}, #{content}, #{relatedNo}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AppNotice notice);

    @Select("SELECT * FROM app_notice WHERE user_id = #{userId} ORDER BY id DESC LIMIT #{limit}")
    List<AppNotice> selectByUser(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM app_notice WHERE user_id = #{userId} AND read_flag = 0")
    long countUnread(Long userId);

    @Update("UPDATE app_notice SET read_flag = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE app_notice SET read_flag = 1 WHERE user_id = #{userId} AND read_flag = 0")
    int markAllRead(Long userId);

    /** 同一用户、同一类型、同一关联单号只保留一条，避免轮询重复写通知 */
    @Select("SELECT COUNT(*) FROM app_notice WHERE user_id = #{userId} AND notice_type = #{noticeType} " +
            "AND related_no = #{relatedNo}")
    long countByRelated(@Param("userId") Long userId, @Param("noticeType") String noticeType,
                        @Param("relatedNo") String relatedNo);
}
