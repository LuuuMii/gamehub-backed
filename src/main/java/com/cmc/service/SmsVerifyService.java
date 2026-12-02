package com.cmc.service;

import com.cmc.common.R;

public interface SmsVerifyService {


    public R sendSmsVerifyCode(String phoneNumber);

    public R checkSmsVerifyCode(String phoneNumber, String code);

}
