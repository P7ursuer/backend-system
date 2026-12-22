package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.AppUser;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AppUserMapper {

    @Select("SELECT * FROM app_user WHERE phone = #{phone}")
    AppUser findByPhone(String phone);

    @Select("SELECT * FROM app_user WHERE id = #{id}")
    AppUser findById(Long id);

    @Insert("INSERT INTO app_user (phone, nickname, login_method, status) " +
            "VALUES (#{phone}, #{nickname}, #{loginMethod}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AppUser user);

    @Update("UPDATE app_user SET nickname = #{nickname}, login_method = #{loginMethod} WHERE id = #{id}")
    int update(AppUser user);
}
