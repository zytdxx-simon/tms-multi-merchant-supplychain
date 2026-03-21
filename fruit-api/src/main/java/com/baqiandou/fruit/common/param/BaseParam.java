package com.baqiandou.fruit.common.param;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.util.StringUtil;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * 参数基础类
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class BaseParam {

    /**
     * useragent;
     */
    @NotEmpty(message = "useragent 不能为空")
    protected String useragent;

    /**
     * 页码
     */
    protected Integer pageNo = 1;

    /**
     * 条数
     */
    protected Integer pageSize = 20;

    public BaseParam setPageNo(Integer pageNo) {
        if (pageNo == null) {
            pageNo = 1;
        }
        this.pageNo = pageNo;
        return this;
    }

    public BaseParam setPageSize(Integer pageSize) {
        if (pageSize == null) {
            pageSize = 20;
        }
        this.pageSize = pageSize;
        return this;
    }

    public Page ofPage() {
        return new Page<>(pageNo, pageSize);
    }

    public UserClientParam userClientParam() {
        UserClientParam userClientParam = new UserClientParam();
        userClientParam.setChannel(StringUtil.getChannelByAgent(this.useragent))
                .setVersion(StringUtil.getVersionByAgent(this.useragent));

        return userClientParam;
    }
}
