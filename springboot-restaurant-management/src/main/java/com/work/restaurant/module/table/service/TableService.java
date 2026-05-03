package com.work.restaurant.module.table.service;
import com.work.restaurant.module.table.entity.TableInfo;
import java.util.List;

public interface TableService {
    List<TableInfo> list();

    List<TableInfo> listUse();

    List<TableInfo> listAll();
}
