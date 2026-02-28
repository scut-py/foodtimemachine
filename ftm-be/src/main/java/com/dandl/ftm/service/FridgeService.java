package com.dandl.ftm.service;

import com.dandl.ftm.pojo.dto.*;
import com.dandl.ftm.pojo.model.Fridge;

public interface FridgeService {
    Fridge findByEmail(String email);
    Fridge register(RegisterDto dto);
    String login(String email, String rawPassword);
    void logout(String token);
    void changePassword(ChangePwdDto dto);
    void forgetPassword(ForgetPwdDto dto);
    void cancelAccount(CancelAccountDto dto);
    Fridge getCurrentByEmail(String email);
    boolean isTokenExpired(String token);
    void updateName(Long id, String name);
}
