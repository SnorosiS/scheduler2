// package com.example.scheduler.Controller;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.validation.BindingResult;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.ModelAttribute;
// import org.springframework.web.bind.annotation.PostMapping;

// import com.example.scheduler.Form.UserAddForm;
// import com.example.scheduler.Service.UserAddService;

// import jakarta.validation.Valid;

// @Controller
// public class UserAddController {

// private static final Logger logger =
// LoggerFactory.getLogger(UserAddController.class);

// @Autowired
// private UserAddService userAddService;

// @GetMapping("/top")
// public String showTopPage() {
// return "top";
// }

// @GetMapping("/show-user-add")
// public String showUserAddPage(Model model) {
// model.addAttribute("userAddForm", new UserAddForm());
// return "user_add";
// }

// @PostMapping("/register-user")
// public String registerUser(
// @Valid @ModelAttribute("userAddForm") UserAddForm userAddForm,
// BindingResult bindingResult,
// Model model) {

// if (bindingResult.hasErrors()) {
// bindingResult.getAllErrors()
// .forEach(error -> logger.error("バリデーションエラー: " + error.getDefaultMessage()));
// return "user_add";
// }

// if (userAddService.existsByUsername(userAddForm.getUsername())) {
// model.addAttribute("error", "このユーザー名はすでに使われています");
// return "user_add";
// }

// userAddService.registerUser(userAddForm);
// model.addAttribute("message", "登録が成功しました！");
// return "top";
// }
// }
