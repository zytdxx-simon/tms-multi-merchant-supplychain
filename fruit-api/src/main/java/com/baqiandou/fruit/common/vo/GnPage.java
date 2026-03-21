package com.baqiandou.fruit.common.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 分页 实体类.
 *
 * @param <T>
 * @author surjur
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class GnPage<T> implements Serializable {

    private static final long serialVersionUID = -349193018729166418L;

    /**
     * 总数
     */
    private Long total;

    /**
     * 列表
     */
    private List<T> rows;
}

