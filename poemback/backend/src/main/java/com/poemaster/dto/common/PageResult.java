package com.poemaster.dto.common;

import lombok.Data;
import java.util.List;

/**
 * 通用分页响应体。
 * 为什么封装成泛型：所有列表接口统一返回结构，前端Axios拦截器可统一处理。
 */
@Data
public class PageResult<T> {

    private List<T> list;
    private Long total;
    private Integer page;
    private Integer size;
    private Integer pages;

    public static <T> PageResult<T> of(List<T> list, Long total, Integer page, Integer size) {
        PageResult<T> result = new PageResult<>();
        result.setList(list);
        result.setTotal(total);
        result.setPage(page);
        result.setSize(size);
        result.setPages((int) Math.ceil((double) total / size));
        return result;
    }
}
