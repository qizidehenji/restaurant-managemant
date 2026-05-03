package com.work.restaurant.module.table.controller;
import com.work.restaurant.common.Result;
import com.work.restaurant.module.table.entity.TableInfo;
import com.work.restaurant.module.table.service.TableService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/table")
public class TableController {
    @Resource
    private TableService tableService;

    @GetMapping("/list")
    public Result<List<TableInfo>> list() {
        return Result.success(tableService.list());
    }

    @GetMapping("/listUse")
    public Result<List<TableInfo>> listUse() {
        return Result.success(tableService.listUse());
    }

    @GetMapping("/listAll")
    public Result<List<TableInfo>> listAll() {

        return Result.success(tableService.listAll());
    }
}
