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
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ShoppingCartDetailDTO {

    /**
     * 有效商品列表
     */
    private List<ShoppingCartRefreshGoodsDetailDTO> effective;

    /**
     * 无效商品列表
     */
    private List<ShoppingCartRefreshGoodsDetailDTO> invalid;

}
