package com.example.scheduler.Form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserAddForm {

    @NotBlank(message = "ユーザー名は必須です")
    @Pattern(regexp = "^[a-zA-Z0-9]{1,15}$", message = "ユーザー名は1～15文字の半角英数字で入力してください。")
    private String username;

    @NotBlank(message = "パスワードは必須です")
    @Pattern(regexp = "^[a-zA-Z0-9]{8,}$", message = "パスワードは8文字以上の半角英数字で入力してください。")
    private String password;
}
