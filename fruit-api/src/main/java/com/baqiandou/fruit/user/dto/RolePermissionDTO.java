package com.baqiandou.fruit.user.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class RolePermissionDTO {

    /**
     * 角色权限
     * type: merchant <br/>
     * permission: <br/>
     * 0没有门店<br/>
     * 1只有一家审核中门店 <br/>
     * 2只有一家审核失败门店<br/>
     * 3有已审核过门店<br/>
     */
    private Integer permission;
}
