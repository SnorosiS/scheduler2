package com.example.scheduler.Controller;

import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.scheduler.Annotation.EventIdRequired;
import com.example.scheduler.Annotation.LoginRequired;
import com.example.scheduler.DTO.UserDto;
import com.example.scheduler.Entity.EventInfoEntity;
import com.example.scheduler.Factory.AttendanceCheckFactory;
import com.example.scheduler.Form.AttendanceCheckForm;
import com.example.scheduler.Service.AttendanceCheckService;
import com.example.scheduler.Service.ValidationService;
import com.example.scheduler.Strategy.ReturnStrategy;
import com.example.scheduler.Validation.Group.ValidationGroup;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AttendanceCheckController {

    private final AttendanceCheckService attendanceCheckService;

    private final AttendanceCheckFactory attendanceCheckFactory;

    private final ValidationService validationService;

    @GetMapping("/get-event-info")
    @LoginRequired
    @EventIdRequired
    public String getEventInfoGet(HttpSession session, Model model) {
        // セッションから予定IDを取得
        UUID eventId = (UUID) session.getAttribute("eventId");
        // 予定IDより予定情報を取得
        EventInfoEntity eventInfo = attendanceCheckService.readEventInfoByEventId(eventId);
        // セッションからログインユーザ情報を取得
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        // ログインユーザ情報・取得予定情報をもとに出欠確認フォームへ変換
        AttendanceCheckForm attendanceCheckForm = attendanceCheckService.toForm(loginUser, eventInfo, null);
        // モデルに出欠確認フォームを渡す
        model.addAttribute("attendanceCheckForm", attendanceCheckForm);
        return "attendance_check";
    }

    @PostMapping("/get-event-info")
    @LoginRequired
    @EventIdRequired
    public String getEventInfoPost(HttpSession session, @RequestParam(required = false) String strategyKey,
            @ModelAttribute AttendanceCheckForm attendanceCheckForm,
            BindingResult bindingResult, Model model) {
        // セッションから予定IDを取得
        UUID eventId = (UUID) session.getAttribute("eventId");
        // 予定IDより予定情報を取得
        EventInfoEntity eventInfo = attendanceCheckService.readEventInfoByEventId(eventId);
        // セッションからログインユーザ情報を取得
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        // ログインユーザ情報・取得予定情報をもとに出欠確認フォームへ変換
        attendanceCheckForm = attendanceCheckService.toForm(loginUser, eventInfo, attendanceCheckForm);

        // POSTされたフォームに対してバリデーションを実施
        validationService.validate(attendanceCheckForm, bindingResult, ValidationGroup.valueOf(strategyKey));
        // 標準バリデーションエラーの場合
        if (bindingResult.hasErrors()) {
            bindingResult.reject("global.error", "バリデーションエラー用メッセージ");
            return "attendance_check";
        }

        // セッションに取得予定情報を保存
        session.setAttribute("eventInfo", eventInfo);
        // セッションに出欠確認フォームを保存
        session.setAttribute("attendanceCheckForm", attendanceCheckForm);
        // strategyを取得
        ReturnStrategy strategy = attendanceCheckFactory.getStrategy(strategyKey);

        return strategy.getTargetPath();
    }

    @GetMapping("/add-potential-date")
    public String addPotentialDate(HttpSession session) {
        // セッションから取得予定情報を取得
        EventInfoEntity eventInfo = (EventInfoEntity) session.getAttribute("eventInfo");
        // セッションから出欠確認フォームを取得
        AttendanceCheckForm attendanceCheckForm = (AttendanceCheckForm) session.getAttribute("attendanceCheckForm");
        // 開催日を1件追加登録(連動して参加者人数分(m件)のユーザ出欠登録)
        attendanceCheckService.savePotentialEvent(eventInfo, attendanceCheckForm);
        // セッションから出欠確認フォームを削除
        session.removeAttribute("attendanceCheckForm");
        return "redirect:/get-event-info";
    }

    @GetMapping("/add-entry-user")
    public String addEntryUser(HttpSession session) {
        // セッションから取得予定情報を取得
        EventInfoEntity eventInfo = (EventInfoEntity) session.getAttribute("eventInfo");
        // セッションから出欠確認フォームを取得
        AttendanceCheckForm attendanceCheckForm = (AttendanceCheckForm) session.getAttribute("attendanceCheckForm");
        // 参加者を1人追加登録(連動して開催日件数分(n件)のユーザ出欠登録)
        attendanceCheckService.saveUserAttendance(eventInfo, attendanceCheckForm);
        // セッションから出欠確認フォームを削除
        session.removeAttribute("attendanceCheckForm");
        return "redirect:/get-event-info";
    }
}
