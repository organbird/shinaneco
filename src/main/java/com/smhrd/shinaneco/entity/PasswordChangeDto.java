package com.smhrd.shinaneco.entity;

import lombok.Data;

@Data
public class PasswordChangeDto {
    private String current_pw;
    private String new_pw;
    private String confirm_new_pw;
}