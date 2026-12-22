package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.AppSession;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AppSessionMapper {

    @Select("SELECT * FROM app_session WHERE token = #{token} AND expires_at > NOW()")
    AppSession findValid(String token);

    @Insert("INSERT INTO app_session (token, user_id, expires_at) VALUES (#{token}, #{userId}, #{expiresAt})")
    int insert(AppSession session);

    @Delete("DELETE FROM app_session WHERE token = #{token}")
    int deleteByToken(String token);

    @Delete("DELETE FROM app_session WHERE expires_at < NOW()")
    int deleteExpired();
}
