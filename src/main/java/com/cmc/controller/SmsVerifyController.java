package com.cmc.controller;

import com.cmc.common.R;
import com.cmc.service.SmsVerifyService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/sms")
public class SmsVerifyController {

    @Autowired
    private SmsVerifyService smsVerifyService;


    @PostMapping("/sendSmsCode")
    public R sendSmsVerifyCode(@Param("phoneNumber") String phoneNumber) {
        return smsVerifyService.sendSmsVerifyCode(phoneNumber);
    }

    @PostMapping("/checkSmsCode")
    public R checkSmsVerifyCode(@Param("phoneNumber") String phoneNumber,
                                @Param("code") String code){
       return smsVerifyService.checkSmsVerifyCode(phoneNumber, code);
    }



}
