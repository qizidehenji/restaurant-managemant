package com.work.restaurant.module.table.service.impl;
import com.work.restaurant.module.table.entity.TableInfo;
import com.work.restaurant.module.table.mapper.TableMapper;
import com.work.restaurant.module.table.service.TableService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import java.util.List;

@Service
public class TableServiceImpl implements TableService {
    @Resource
    private TableMapper tableMapper;

    @Override
    public List<TableInfo> list() {
        return tableMapper.list();
    }

    @Override
    public List<TableInfo> listUse() {
        return tableMapper.listUse();
    }

    @Override
    public List<TableInfo> listAll() {
        return tableMapper.listAll();
    }
}
