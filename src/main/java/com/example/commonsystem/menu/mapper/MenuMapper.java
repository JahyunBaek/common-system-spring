package com.example.commonsystem.menu.mapper;

import com.example.commonsystem.menu.model.MenuRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface MenuMapper {
    List<MenuRecord> selectAll();
    Optional<MenuRecord> selectById(@Param("menuId") long menuId);

    int insert(MenuRecord record);
    int update(MenuRecord record);
    int delete(@Param("menuId") long menuId);

    int updateParentAndSort(@Param("menuId") long menuId,
                            @Param("parentMenuId") Long parentMenuId,
                            @Param("sortOrder") int sortOrder);
}
