package com.baqiandou.fruit.common.param;

import com.baqiandou.fruit.common.enumm.Channel;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class UserClientParam {

    private String channel;

    private String version;
}
