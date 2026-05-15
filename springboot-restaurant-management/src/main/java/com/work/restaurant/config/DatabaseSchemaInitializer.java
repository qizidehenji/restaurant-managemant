package com.work.restaurant.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSchemaInitializer {

    @Resource
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute("""
                alter table order_info
                modify column order_status varchar(20) null default '0'
                """);
        addColumnIfMissing("order_info", "order_remark", "varchar(500) null");
        addColumnIfMissing("order_info", "remind_count", "int not null default 0");
        addColumnIfMissing("order_info", "last_remind_time", "datetime null");
        addColumnIfMissing("order_info", "last_remind_by", "varchar(32) null");

        jdbcTemplate.execute("""
                create table if not exists restaurant_business_status (
                    id bigint primary key auto_increment,
                    manual_mode varchar(32) not null default 'AUTO',
                    business_date date null,
                    delay_until datetime null,
                    updated_by bigint null,
                    updated_at datetime not null default current_timestamp on update current_timestamp
                )
                """);
        jdbcTemplate.execute("""
                insert into restaurant_business_status (manual_mode, business_date, delay_until, updated_by)
                select 'AUTO', null, null, null
                from dual
                where not exists (
                    select 1 from restaurant_business_status
                )
                """);
    }

    private void addColumnIfMissing(String tableName, String columnName, String definition) {
        Integer count = jdbcTemplate.queryForObject(
                """
                select count(*)
                from information_schema.columns
                where table_schema = database()
                  and table_name = ?
                  and column_name = ?
                """,
                Integer.class,
                tableName,
                columnName
        );

        if (count != null && count == 0) {
            jdbcTemplate.execute("alter table " + tableName + " add column " + columnName + " " + definition);
        }
    }
}
