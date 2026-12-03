package com.cmc.controller;

import com.cmc.common.R;
import com.cmc.service.SmsVerifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/sms")
public class SmsVerifyController {

    @Autowired
    private SmsVerifyService smsVerifyService;


    @PostMapping("/sendSmsCode")
    public R sendSmsVerifyCode(@RequestParam("phoneNumber") String phoneNumber) {
        return smsVerifyService.sendSmsVerifyCode(phoneNumber);
    }

    @PostMapping("/checkSmsCode")
    public R checkSmsVerifyCode(@RequestParam("phoneNumber") String phoneNumber,
                                @RequestParam("code") String code){
       return smsVerifyService.checkSmsVerifyCode(phoneNumber, code);
    }



}
