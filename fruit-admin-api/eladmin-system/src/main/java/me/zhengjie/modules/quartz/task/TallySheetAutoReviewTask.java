package me.zhengjie.modules.quartz.task;

import lombok.extern.slf4j.Slf4j;
import me.zhengjie.db.dao.TallySheetDao;
import me.zhengjie.db.entity.TallySheetEntity;
import me.zhengjie.enums.TallySheetStatusEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author surjur <br/>
 * 理货单自动审查 凌晨2点
 */
@Slf4j
@Component
public class TallySheetAutoReviewTask {

    @Value("${spring.profiles.active}")
    private String active;

    @Resource
    private TallySheetDao tallySheetDao;

    /**
     * 理货单自动审查
     */
    @Transactional(rollbackFor = Exception.class)
    public void run() {
        if (active.equals("local")) {
            return;
        }

        //把待审查的理货单自定变为已审查
        tallySheetDao.lambdaUpdate()
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.TO_REVIEW.getValue())
                .set(TallySheetEntity::getStatus, TallySheetStatusEnum.HAD_REVIEW.getValue())
                .update();
    }

}
