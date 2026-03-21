package com.baqiandou.fruit.goods.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingCartDTO {

    /**
     * 有效商品列表
     */
    private List<ShoppingCartGoodsDTO> effective;

    /**
     * 无效商品列表
     */
    private List<ShoppingCartGoodsDTO> invalid;

}
