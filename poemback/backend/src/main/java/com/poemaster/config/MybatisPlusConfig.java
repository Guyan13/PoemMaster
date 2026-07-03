package com.poemaster.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * MyBatis-Plus 配置。
 * 为什么需要 MetaObjectHandler：统一处理 created_at / updated_at 字段填充，避免每个Service手动设置。
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.POSTGRE_SQL));
        return interceptor;
    }

    /**
     * 注册慢 SQL 拦截器到 SqlSessionFactory。
     */
    @Bean
    public org.springframework.core.io.Resource slowSqlInterceptorRegistration(
            SqlSessionFactory sqlSessionFactory,
            com.poemaster.interceptor.SlowSqlInterceptor slowSqlInterceptor) {
        sqlSessionFactory.getConfiguration().addInterceptor(slowSqlInterceptor);
        return null;
    }

    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                Instant now = Instant.now();
                LocalDateTime ldt = LocalDateTime.now();
                this.strictInsertFill(metaObject, "createdAt", Instant.class, now);
                this.strictInsertFill(metaObject, "updatedAt", Instant.class, now);
                this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, ldt);
                this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, ldt);
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                Instant now = Instant.now();
                LocalDateTime ldt = LocalDateTime.now();
                this.strictUpdateFill(metaObject, "updatedAt", Instant.class, now);
                this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, ldt);
            }
        };
    }
}
