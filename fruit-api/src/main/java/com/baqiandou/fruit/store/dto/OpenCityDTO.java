package com.baqiandou.fruit.store.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 开通区域表(OpenCity)表实体类
 *
 * @author surjur
 * @since 2021-11-09 19:07:05
 */
@Data
@Accessors(chain = true)
public class OpenCityDTO {

    /**
     * 上级code
     */
    private String parentCode;

    /**
     * 市名称
     */
    private String name;

    /**
     * 市code
     */
    private String code;
}
