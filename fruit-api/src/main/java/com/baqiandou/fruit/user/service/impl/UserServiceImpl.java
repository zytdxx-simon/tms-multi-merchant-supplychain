package com.baqiandou.fruit.user.service.impl;

import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baqiandou.fruit.common.cache.UserRedisCache;
import com.baqiandou.fruit.common.db.dao.MerchantInfoDao;
import com.baqiandou.fruit.common.db.dao.StoreInfoDao;
import com.baqiandou.fruit.common.db.dao.UserInfoDao;
import com.baqiandou.fruit.common.db.dao.UserThirdAccountInfoDao;
import com.baqiandou.fruit.common.db.entity.MerchantInfoEntity;
import com.baqiandou.fruit.common.db.entity.StoreInfoEntity;
import com.baqiandou.fruit.common.db.entity.UserInfoEntity;
import com.baqiandou.fruit.common.db.entity.UserThirdAccountInfoEntity;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.enumm.Code;
import com.baqiandou.fruit.common.enumm.StatusEnum;
import com.baqiandou.fruit.common.enumm.redis.SmsRedisKeyEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.jwt.JwtUtils;
import com.baqiandou.fruit.common.platform.weixin.impl.DriverWxMaOauth2;
import com.baqiandou.fruit.common.platform.weixin.impl.WxMaOauth2;
import com.baqiandou.fruit.common.platform.weixin.request.MaGetPhoneInfoRequest;
import com.baqiandou.fruit.common.util.RedisUtil;
import com.baqiandou.fruit.common.util.ShiroUtil;
import com.baqiandou.fruit.common.util.StringUtil;
import com.baqiandou.fruit.user.dto.RolePermissionDTO;
import com.baqiandou.fruit.user.dto.UserDTO;
import com.baqiandou.fruit.user.enums.AuditStatusEnum;
import com.baqiandou.fruit.user.enums.LoginTypeEnum;
import com.baqiandou.fruit.user.enums.RolePermissionEnum;
import com.baqiandou.fruit.user.enums.UserTypeEnum;
import com.baqiandou.fruit.user.param.LoginParam;
import com.baqiandou.fruit.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 用户信息接口
 * @author surjur
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Value("${jwt.expire-time}")
    private Integer jwtExpireTime;

    @Resource
    private WxMaOauth2 wxMaOauth2;

    @Resource(name = "driverWxMaOauth2")
    private DriverWxMaOauth2 driverWxMaOauth2;

    @Resource
    private UserInfoDao userInfoDao;

    @Resource
    private MerchantInfoDao merchantInfoDao;

    @Resource
    private UserThirdAccountInfoDao userThirdAccountInfoDao;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private UserRedisCache userRedisCache;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UserDTO login(LoginParam loginParam) {
        log.info("【UserServiceImpl.login】开始执行");
        log.info("登录方式: {}", loginParam.getLoginType());
        
        LoginTypeEnum loginTypeEnum = LoginTypeEnum.getByValue(loginParam.getLoginType());
        switch (loginTypeEnum) {
            case AUTH:
                log.info("使用授权登录方式");
                MaGetPhoneInfoRequest maGetPhoneInfoRequest = new MaGetPhoneInfoRequest();
                maGetPhoneInfoRequest.setOpenId(loginParam.getOpenId())
                        .setIv(loginParam.getIv())
                        .setEncryptedData(loginParam.getEncryptedData())
                        .setSignature(loginParam.getSignature())
                        .setRawData(loginParam.getRawData());
                
                log.info("开始解密手机号");
                log.info("openId: {}", loginParam.getOpenId());
                log.info("encryptedData长度: {}", loginParam.getEncryptedData() != null ? loginParam.getEncryptedData().length() : 0);
                log.info("iv长度: {}", loginParam.getIv() != null ? loginParam.getIv().length() : 0);
                
                WxMaPhoneNumberInfo phoneInfo;
                try {
                    if (UserTypeEnum.DRIVER.getValue().equals(loginParam.getUserType())) {
                        log.info("使用司机端解密");
                        phoneInfo = driverWxMaOauth2.getPhoneInfo(maGetPhoneInfoRequest);
                    } else {
                        log.info("使用商户端解密");
                        phoneInfo = wxMaOauth2.getPhoneInfo(maGetPhoneInfoRequest);
                    }
                    
                    if (phoneInfo != null) {
                        loginParam.setPhone(phoneInfo.getPhoneNumber());
                        log.info("手机号解密成功: {}", phoneInfo.getPhoneNumber());
                    } else {
                        log.error("手机号解密返回null");
                        throw new BizException("手机号解密失败");
                    }
                } catch (Exception e) {
                    log.error("手机号解密失败", e);
                    log.error("错误信息: {}", e.getMessage());
                    throw new BizException("手机号解密失败: " + e.getMessage());
                }
                break;
            case SMS:
                log.info("使用短信验证码登录");
                log.info("手机号: {}", loginParam.getPhone());
                Object verifyCode = redisUtil.get(SmsRedisKeyEnum.LOGIN_PHONE_VERIFY_CODE.getValue() + loginParam.getPhone());
                if (ObjectUtil.isEmpty(verifyCode)) {
                    log.error("验证码已过期");
                    throw new BizException("验证码过期，请重新获取");
                }
                if (!Convert.toStr(verifyCode).equals(loginParam.getVerifyCode())) {
                    log.error("验证码错误");
                    throw new BizException("验证码错误");
                }
                log.info("验证码验证成功");
                break;
            default:
                log.error("登录方式错误: {}", loginParam.getLoginType());
                throw new BizException("登录方式错误");
        }
        
        if (StrUtil.isEmpty(loginParam.getPhone())) {
            log.error("手机号码为空");
            throw new BizException("手机号码获取失败，请联系管理员");
        }

        log.info("开始保存或更新用户信息");
        UserDTO userDTO = saveOrUpdateUser(loginParam);
        log.info("用户信息保存成功，userInfoCode: {}", userDTO.getUserInfoCode());

        //获取角色状态和角色id
        log.info("开始获取用户权限");
        RolePermissionDTO rolePermissionDTO = rolePermission(userDTO);
        userDTO.setRolePermission(rolePermissionDTO.getPermission());
        log.info("用户权限: {}", rolePermissionDTO.getPermission());
        
        if (rolePermissionDTO.getPermission() == 3) {
            log.info("用户已认证，可以正常下单");
        } else {
            log.info("用户未认证，需要提交商户申请");
        }

        log.info("【UserServiceImpl.login】执行完成");
        return userDTO;
    }

    @Override
    public UserDTO getInfo(UserDTO userDTO) {
        UserDTO user;
        if (ObjectUtil.isNull(userDTO)) {
            user = ShiroUtil.getUser();
        } else {
            user = userRedisCache.getUserById(userDTO);
        }
        if (ObjectUtil.isNull(user)) {
            LambdaQueryWrapper<UserThirdAccountInfoEntity> thirdAccountEntityLambdaQueryWrapper = Wrappers.lambdaQuery();
            thirdAccountEntityLambdaQueryWrapper.eq(UserThirdAccountInfoEntity::getUserInfoCode, userDTO.getUserInfoCode())
                    .eq(UserThirdAccountInfoEntity::getChannel, userDTO.getChannel());
            UserThirdAccountInfoEntity userThirdAccountInfoEntity = userThirdAccountInfoDao.getOne(thirdAccountEntityLambdaQueryWrapper);
            if (ObjectUtil.isNull(userThirdAccountInfoEntity)) {
                return null;
            }
            if (StatusEnum.FREEZE.getValue().equals(userThirdAccountInfoEntity.getStatus())) {
                throw new BizException(Code.FREEZE, Code.FREEZE.getMsg());
            }

            LambdaQueryWrapper<UserInfoEntity> userEntityLambdaQueryWrapper = Wrappers.lambdaQuery();
            userEntityLambdaQueryWrapper.eq(UserInfoEntity::getUserInfoCode, userDTO.getUserInfoCode());
            UserInfoEntity userInfoEntity = userInfoDao.getOne(userEntityLambdaQueryWrapper);
            if(StatusEnum.FREEZE.getValue().equals(userInfoEntity.getStatus())) {
                throw new BizException(Code.FREEZE, Code.FREEZE.getMsg());
            }

            user = BeanUtil.toBean(userInfoEntity, UserDTO.class);
            user.setThirdAccountUid(userThirdAccountInfoEntity.getThirdAccountUid())
                    .setIsAttention(userThirdAccountInfoEntity.getIsAttention())
                    .setIsAuth(userThirdAccountInfoEntity.getIsAuth())
                    .setChannel(userThirdAccountInfoEntity.getChannel());

            //如果user不为null, 查询这个用户所属类型的id和权限
            if (ObjectUtil.isNotNull(user)) {
                RolePermissionDTO rolePermissionDTO = rolePermission(user);
                user.setRolePermission(rolePermissionDTO.getPermission());
            }

            //设置缓存
            userRedisCache.setIdUser(user);

            return user;
        }

        return user;
    }

    @Override
    public UserDTO refreshLogin(String token) {
        UserDTO userDTO = JwtUtils.getUserDTOSimple(token);
        UserDTO user = this.getInfo(userDTO);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        //生成jwt token
        String jwtToken = JwtUtils.sign(user.getUserInfoCode(), user.getType(), user.getLoginSalt(), this.jwtExpireTime, user.getChannel());
        user.setToken(jwtToken);
        //清除缓存
        userRedisCache.deleteUserId(user);
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    UserDTO saveOrUpdateUser(LoginParam loginParam) {
        String salt = JwtUtils.generateSalt();
        
        // 先根据手机号查询用户
        UserInfoEntity userInfoEntity = userInfoDao.lambdaQuery()
                .eq(UserInfoEntity::getPhone, loginParam.getPhone())
                .eq(UserInfoEntity::getType, loginParam.getUserType())
                .one();
        
        // 根据openid查询第三方账号
        UserThirdAccountInfoEntity userThirdAccountInfoEntity = userThirdAccountInfoDao.lambdaQuery()
                .eq(UserThirdAccountInfoEntity::getThirdAccountUid, loginParam.getOpenId())
                .one();
        
        // 重要逻辑：如果手机号不存在，但openid已绑定其他用户，则使用已绑定的用户（支持手机号变更）
        if (ObjectUtil.isNull(userInfoEntity) && ObjectUtil.isNotNull(userThirdAccountInfoEntity) 
                && StrUtil.isNotEmpty(userThirdAccountInfoEntity.getUserInfoCode())) {
            log.info("手机号未注册，但openid已绑定用户，使用已绑定用户: {}", userThirdAccountInfoEntity.getUserInfoCode());
            userInfoEntity = userInfoDao.lambdaQuery()
                    .eq(UserInfoEntity::getUserInfoCode, userThirdAccountInfoEntity.getUserInfoCode())
                    .eq(UserInfoEntity::getType, loginParam.getUserType())
                    .one();
            
            if (ObjectUtil.isNotNull(userInfoEntity)) {
                // 自动更新用户手机号（支持用户换号后仍可通过微信登录）
                log.info("自动更新用户手机号: {} -> {}", userInfoEntity.getPhone(), loginParam.getPhone());
                String oldPhone = userInfoEntity.getPhone();
                userInfoEntity.setPhone(loginParam.getPhone());
                log.info("用户 {} 的手机号已从 {} 更新为 {}", userInfoEntity.getUserInfoCode(), oldPhone, loginParam.getPhone());
            }
        }
        
        if (ObjectUtil.isNull(userInfoEntity)) {
            //司机账号需要后台添加
            //todo: 后面业务员端绑定微信账号问题注意下，简单方式就直接不绑定第三方
            if (UserTypeEnum.DRIVER.getValue().equals(loginParam.getUserType())) {
                throw new BizException("请联系客服添加司机账号");
            }

            String random = StringUtil.generateUniqueCode(6);
            String defaultNickname = "集采采" + random;

            //创建用户
            userInfoEntity = new UserInfoEntity();
            userInfoEntity.setUserInfoCode(StringUtil.generateDataUniqueCode())
                    .setAvatar("")
                    .setNickname(defaultNickname)
                    .setPhone(loginParam.getPhone())
                    .setLoginSalt(salt)
                    .setType(loginParam.getUserType());
            userInfoDao.save(userInfoEntity);
            log.info("创建新用户: {}, 手机号: {}", userInfoEntity.getUserInfoCode(), loginParam.getPhone());

            //更新平台关联账号，所以微信只能通知当前登录的账号
            userThirdAccountInfoEntity.setUserInfoCode(userInfoEntity.getUserInfoCode()).setUpdateTime(new Date());
            userThirdAccountInfoDao.updateById(userThirdAccountInfoEntity);
            //公众号账号也把userInfoCode同步掉
            userThirdAccountInfoDao.lambdaUpdate()
                    .eq(UserThirdAccountInfoEntity::getThirdAccountPlatformId, userThirdAccountInfoEntity.getThirdAccountPlatformId())
                    .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                    .set(UserThirdAccountInfoEntity::getUserInfoCode, userInfoEntity.getUserInfoCode())
                    .update();
        } else {
            if (StatusEnum.FREEZE.getValue().equals(userInfoEntity.getStatus())) {
                throw new BizException(Code.FREEZE, Code.FREEZE.getMsg());
            }
            userInfoEntity.setLoginSalt(salt).setUpdateTime(new Date());
            userInfoDao.updateById(userInfoEntity);
            log.info("更新已存在用户: {}, 手机号: {}", userInfoEntity.getUserInfoCode(), userInfoEntity.getPhone());
        }

        //强行更新下第三方账号信息，因为司机可能是后台生成的，这个时候还没有绑定微信账号
        //微信不换，更换手机号码登录，也需要更新下
        //唯一要注意的是 一个user_info_code不可能同时对应相同渠道的两个第三方账号
        if (ObjectUtil.isNotNull(userThirdAccountInfoEntity) && ObjectUtil.isNotNull(userThirdAccountInfoEntity.getThirdAccountId())) {
            List<UserThirdAccountInfoEntity> existList = userThirdAccountInfoDao.lambdaQuery()
                    .eq(UserThirdAccountInfoEntity::getUserInfoCode, userInfoEntity.getUserInfoCode())
                    .eq(UserThirdAccountInfoEntity::getChannel, userThirdAccountInfoEntity.getChannel())
                    .ne(UserThirdAccountInfoEntity::getThirdAccountId, userThirdAccountInfoEntity.getThirdAccountId())
                    .list();
            if (existList.size() > 0) {
                log.warn("用户 {} 尝试绑定多个同渠道账号，当前openid={}, 已绑定openid={}", 
                        userInfoEntity.getUserInfoCode(), 
                        userThirdAccountInfoEntity.getThirdAccountUid(),
                        existList.get(0).getThirdAccountUid());
                throw new BizException("该微信已绑定其他手机号，请使用绑定的手机号登录");
            }
            userThirdAccountInfoEntity.setUserInfoCode(userInfoEntity.getUserInfoCode()).setUpdateTime(new Date());
            userThirdAccountInfoDao.updateById(userThirdAccountInfoEntity);
            log.info("更新第三方账号绑定: userInfoCode={}, openid={}", userInfoEntity.getUserInfoCode(), userThirdAccountInfoEntity.getThirdAccountUid());
        }

        UserDTO userDTO = BeanUtil.toBean(userInfoEntity, UserDTO.class);
        userDTO.setThirdAccountUid(userThirdAccountInfoEntity.getThirdAccountUid())
                .setIsAttention(userThirdAccountInfoEntity.getIsAttention())
                .setIsAuth(userThirdAccountInfoEntity.getIsAuth())
                .setChannel(userThirdAccountInfoEntity.getChannel());
        //生成jwt token
        String jwtToken = JwtUtils.sign(userDTO.getUserInfoCode(), userDTO.getType(), salt, this.jwtExpireTime, loginParam.userClientParam().getChannel());
        userDTO.setToken(jwtToken);

        //清除缓存
        userRedisCache.deleteUserId(userDTO);

        return userDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    RolePermissionDTO rolePermission(UserDTO userDTO) {
        UserTypeEnum userTypeEnum = UserTypeEnum.getByValue(userDTO.getType());
        RolePermissionDTO rolePermissionDTO = new RolePermissionDTO();
        switch (userTypeEnum) {
            case MERCHANT:
                MerchantInfoEntity merchantInfoEntity = merchantInfoDao.lambdaQuery()
                        .eq(MerchantInfoEntity::getUserInfoCode, userDTO.getUserInfoCode())
                        .one();
                //如果存在商户，判断下这个商户门店审核情况
                if (ObjectUtil.isNotNull(merchantInfoEntity)) {
                    //总门店
                    Integer allCount = storeInfoDao.lambdaQuery()
                            .eq(StoreInfoEntity::getMerchantInfoCode, merchantInfoEntity.getMerchantInfoCode())
                            .count();
                    //如果总门店为0，说明没有申请过
                    if (allCount == 0) {
                        rolePermissionDTO.setPermission(RolePermissionEnum.ZERO.getValue());
                    } else {
                        //有审核已通过门店
                        Integer approvedCount = storeInfoDao.lambdaQuery()
                                .eq(StoreInfoEntity::getMerchantInfoCode, merchantInfoEntity.getMerchantInfoCode())
                                .eq(StoreInfoEntity::getAuditStatus, AuditStatusEnum.APPROVED.getValue())
                                .count();
                        if (approvedCount > 0) {
                            rolePermissionDTO.setPermission(RolePermissionEnum.THREE.getValue());
                        } else {
                            if (allCount == 1) {
                                //只有一家且审核中
                                Integer auditCount = storeInfoDao.lambdaQuery()
                                        .eq(StoreInfoEntity::getMerchantInfoCode, merchantInfoEntity.getMerchantInfoCode())
                                        .eq(StoreInfoEntity::getAuditStatus, AuditStatusEnum.AUDIT.getValue())
                                        .count();
                                //只有一家且审核失败
                                Integer failCount = storeInfoDao.lambdaQuery()
                                        .eq(StoreInfoEntity::getMerchantInfoCode, merchantInfoEntity.getMerchantInfoCode())
                                        .eq(StoreInfoEntity::getAuditStatus, AuditStatusEnum.FAIL.getValue())
                                        .count();
                                if (auditCount > 0) {
                                    rolePermissionDTO.setPermission(RolePermissionEnum.ONE.getValue());
                                }
                                if (failCount > 0) {
                                    rolePermissionDTO.setPermission(RolePermissionEnum.TWO.getValue());
                                }
                            }
                        }
                    }
                } else {
                    merchantInfoEntity = new MerchantInfoEntity();
                    merchantInfoEntity.setMerchantInfoCode(userDTO.getUserInfoCode())
                            .setLoginAccount(userDTO.getPhone())
                            .setUserInfoCode(userDTO.getUserInfoCode());
                    merchantInfoDao.save(merchantInfoEntity);
                    rolePermissionDTO.setPermission(RolePermissionEnum.ZERO.getValue());
                }
                break;
            case DRIVER:
                rolePermissionDTO.setPermission(0);
                break;
            default:
                throw new BizException("账号类型不存在");
        }

        return rolePermissionDTO;
    }
}
