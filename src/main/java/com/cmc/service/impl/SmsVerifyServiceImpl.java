package com.cmc.service.impl;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dypnsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dypnsapi20170525.models.CheckSmsVerifyCodeRequest;
import com.aliyun.sdk.service.dypnsapi20170525.models.CheckSmsVerifyCodeResponse;
import com.aliyun.sdk.service.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.sdk.service.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.cmc.common.R;
import com.cmc.service.SmsVerifyService;
import com.cmc.utils.RedisUtil;
import com.google.gson.Gson;
import darabonba.core.client.ClientOverrideConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class SmsVerifyServiceImpl implements SmsVerifyService {

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Override
    public R sendSmsVerifyCode(String phoneNumber) {

        String redisKey = "sms:code:" + phoneNumber;

        // 1. Redis 原子操作：不存在才设置，过期时间120秒
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(redisKey, "1", 120, TimeUnit.SECONDS);


        if (!Boolean.TRUE.equals(success)) {
            Long expire = redisTemplate.getExpire(redisKey, TimeUnit.SECONDS);
            return R.error(429,"请勿重复发送验证码!",expire);
        }

        try {
            StaticCredentialProvider provider = getProvider();

            try (AsyncClient client = AsyncClient.builder()
                    .region("cn-hangzhou")
                    .credentialsProvider(provider)
                    .overrideConfiguration(
                            ClientOverrideConfiguration.create()
                                    .setEndpointOverride("dypnsapi.aliyuncs.com")
                    )
                    .build()) {

                SendSmsVerifyCodeRequest request =
                        SendSmsVerifyCodeRequest.builder()
                                .phoneNumber(phoneNumber)
                                .signName("恒创联众")
                                .templateCode("100001")
                                .templateParam("{\"code\":\"##code##\",\"min\":\"5\"}")
                                .build();

                SendSmsVerifyCodeResponse resp =
                        client.sendSmsVerifyCode(request).get();

                if (resp != null && resp.getStatusCode() == 200) {
                    return R.ok("短信发送成功!");
                }

                // 发送失败，删除限流记录
                redisTemplate.delete(redisKey);

                return R.error("短信发送失败，请稍后重试!");

            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            redisTemplate.delete(redisKey);

            return R.error("短信发送中断!");

        } catch (Exception e) {

            e.printStackTrace();
            redisTemplate.delete(redisKey);

            return R.error("短信服务调用失败!");
        }
    }

    @Override
    public R checkSmsVerifyCode(String phoneNumber, String code) {

        String sendKey = "sms:code:" + phoneNumber;
        String failKey = "sms:verify:" + phoneNumber;

        // 1. 判断是否已经达到最大错误次数
        Integer failCount = (Integer) redisTemplate.opsForValue().get(failKey);

        if (failCount != null && failCount >= 5) {
            return R.error("验证码错误次数过多，请稍后再试!");
        }

        StaticCredentialProvider provider = getProvider();

        try (AsyncClient client = AsyncClient.builder()
                .region("cn-hangzhou")
                .credentialsProvider(provider)
                .overrideConfiguration(
                        ClientOverrideConfiguration.create()
                                .setEndpointOverride("dypnsapi.aliyuncs.com")
                )
                .build()) {

            CheckSmsVerifyCodeRequest request =
                    CheckSmsVerifyCodeRequest.builder()
                            .phoneNumber(phoneNumber)
                            .verifyCode(code)
                            .build();

            CheckSmsVerifyCodeResponse resp =
                    client.checkSmsVerifyCode(request).get();

            if (resp != null && resp.getStatusCode() == 200) {

                // 2. 验证成功，删除发送记录和错误次数
                redisTemplate.delete(sendKey);
                redisTemplate.delete(failKey);

                return R.ok("验证成功!");
            }

            // 3. 验证失败，错误次数 +1
            Long count = redisTemplate.opsForValue().increment(failKey);

            // 第一次失败时设置过期时间
            if (count != null && count == 1) {
                redisTemplate.expire(failKey, 300, TimeUnit.SECONDS);
            }

            return R.error("验证码错误!");

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return R.error("验证码验证中断!");

        } catch (ExecutionException e) {

            e.printStackTrace();
            return R.error("验证码验证异常!");

        } catch (Exception e) {

            e.printStackTrace();
            return R.error("验证码服务调用失败!");
        }
    }

    private StaticCredentialProvider getProvider(){
        String accessKeyId = System.getProperty("ALIYUN_KEYID");
        String accessKeySecret = System.getProperty("ALIYUN_KEYSECRET");


        return StaticCredentialProvider.create(Credential.builder()
                .accessKeyId(accessKeyId)
                .accessKeySecret(accessKeySecret)
                .build());


    }

}
