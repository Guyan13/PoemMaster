package com.poemaster.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Properties;

/**
 * 慢 SQL 拦截器。
 *
 * <p>拦截 MyBatis Executor.query 方法，当 SQL 执行耗时超过阈值时记录 WARN 日志，
 * 便于后续索引优化与性能调优。
 */
@Slf4j
@Component
@Intercepts({
    @Signature(type = Executor.class, method = "query",
        args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})
})
public class SlowSqlInterceptor implements Interceptor {

    /** 慢 SQL 阈值（毫秒），默认 500ms。 */
    @Value("${poemaster.slow-sql.threshold-ms:500}")
    private long thresholdMs;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        long start = System.currentTimeMillis();
        Object result;
        try {
            result = invocation.proceed();
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            if (elapsed > thresholdMs) {
                MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
                log.warn("[SlowSQL] {} | {}ms | threshold={}ms", ms.getId(), elapsed, thresholdMs);
            }
        }
        return result;
    }

    @Override
    public void setProperties(Properties properties) {
        // no custom properties
    }
}
