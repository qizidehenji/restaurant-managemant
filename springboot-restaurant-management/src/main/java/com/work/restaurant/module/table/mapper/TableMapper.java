package com.work.restaurant.module.table.mapper;
import com.work.restaurant.module.table.entity.TableInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface TableMapper {
    List<TableInfo> list();
    TableInfo getByTableNo(String tableNo);
    int updateStatus(TableInfo table);

    List<TableInfo> listUse();

    List<TableInfo> listAll();
}
