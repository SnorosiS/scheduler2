package com.example.scheduler.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.scheduler.DTO.EventInfoDto;
import com.example.scheduler.DTO.PotentialEventDto;
import com.example.scheduler.DTO.UserAttendanceDto;
import com.example.scheduler.DTO.UserDto;
import com.example.scheduler.Entity.EventInfoEntity;
import com.example.scheduler.Entity.PotentialEventEntity;
import com.example.scheduler.Entity.UserAttendanceEntity;
import com.example.scheduler.Form.AttendanceCheckForm;
import com.example.scheduler.Repository.EventInfoRepository;
import com.example.scheduler.Repository.PotentialEventRepository;
import com.example.scheduler.Repository.UserAttendanceRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttendanceCheckService {

    private final IdGeneratorService idGeneratorService;

    private final EventInfoRepository eventInfoRepository;

    private final PotentialEventRepository potentialEventRepository;

    private final UserAttendanceRepository userAttendanceRepository;

    // 予定情報参照メソッド(※予定ID検索)
    public EventInfoEntity readEventInfoByEventId(UUID eventId) {
        EventInfoEntity eventInfo = eventInfoRepository.findWithPotentialEventsByEventId(eventId).orElse(null);
        // 取得0件の場合はそのままnullを返却
        if (eventInfo == null) {
            return eventInfo;
        }
        // 取得1件で削除フラグONの場合はnullを返却
        if (eventInfo.getDeleteFlg() == true) {
            return null;
        }
        // 最終的に取得できた1件を返却
        return eventInfo;
    }

    // エンティティからフォームに変換するメソッド
    public AttendanceCheckForm toForm(UserDto loginUser, EventInfoEntity eventInfo,
            AttendanceCheckForm attendanceCheckForm) {
        // 共通処理用変数の初期化
        AttendanceCheckForm acf;
        if (attendanceCheckForm == null) {
            // 表示専用ルート(GETリクエストルート)の場合は、新規インスタンス生成
            acf = new AttendanceCheckForm();
        } else {
            // テーブル更新ルート(POSTリクエストルート)の場合は、中身のみ更新
            acf = attendanceCheckForm;
        }
        // 取得0件の場合は早期リターン
        if (eventInfo == null) {
            return acf;
        }
        // formの各フィールドにDTOをセット
        acf.setLoginUser(loginUser);
        acf.setEventInfo(this.toEventInfoDtoFromEntity(eventInfo));
        List<PotentialEventEntity> potentialEventSortedList = this.sortPotentialEventEntityList(eventInfo);
        acf.setPotentialEventList(this.toPotentialEventDtoListFromEntity(potentialEventSortedList));
        acf.setUserAttendanceList(this.toUserAttendanceDtoListFromEntity(potentialEventSortedList));
        if (attendanceCheckForm != null) {
            acf.setStartDateTime(attendanceCheckForm.getStartDateTime());
            acf.setEndDateTime(attendanceCheckForm.getEndDateTime());
            acf.setEntryUserName(attendanceCheckForm.getEntryUserName());
        }
        return acf;
    }

    // 取得予定情報をもとに予定情報DTOに変換
    private EventInfoDto toEventInfoDtoFromEntity(EventInfoEntity eventInfo) {
        return new EventInfoDto(eventInfo.getEventId(), eventInfo.getEventTitle(), eventInfo.getOutline());
    }

    // 取得予定情報をもとに開催日昇順でソートした開催日リストを作成
    private List<PotentialEventEntity> sortPotentialEventEntityList(EventInfoEntity eventInfo) {
        List<PotentialEventEntity> potentialEventSortedList = new ArrayList<>(eventInfo.getPotentialEventEntitySet())
                .stream()
                .sorted((PotentialEventEntity p1, PotentialEventEntity p2) -> p1.getStartDateTime()
                        .compareTo(p2.getStartDateTime()))
                .collect(Collectors.toList());
        return potentialEventSortedList;
    }

    // 開催日の昇順でソートされた取得開催日をもとに開催日DTOリストに変換
    private List<PotentialEventDto> toPotentialEventDtoListFromEntity(
            List<PotentialEventEntity> potentialEventSortedList) {
        // 開催日DTOリストインスタンス生成
        List<PotentialEventDto> potentialEventDtoList = new ArrayList<>();
        // 開催日が0件の場合は早期リターン
        if (potentialEventSortedList.isEmpty()) {
            return potentialEventDtoList;
        }
        // 取得開催日をもとに開催日DTOリストに変換
        potentialEventDtoList.addAll(
                potentialEventSortedList.stream().map(p -> new PotentialEventDto(p.getPotentialDateId(),
                        this.getPotentialDateRange(p.getStartDateTime(), p.getEndDateTime())))
                        .collect(Collectors.toList()));
        return potentialEventDtoList;
    }

    // 開催日の昇順でソートされた取得開催日と取得出欠情報をもとにユーザ出欠DTOリストに変換
    private List<UserAttendanceDto> toUserAttendanceDtoListFromEntity(
            List<PotentialEventEntity> potentialEventSortedList) {
        // ユーザ出欠DTOリストインスタンス生成
        List<UserAttendanceDto> userAttendanceDtoList = new ArrayList<>();
        // 開催日リスト1件目より参加者リストを取得
        List<UserAttendanceEntity> userAttendanceList = new ArrayList<>(potentialEventSortedList.stream()
                .findFirst().get().getUserAttendanceEntitySet());
        // 参加者が0件の場合は早期リターン
        if (userAttendanceList.isEmpty()) {
            return userAttendanceDtoList;
        }
        // 参加者リストを登録日時でソート
        List<UserAttendanceEntity> userAttendanceSortedList = userAttendanceList.stream()
                .sorted((UserAttendanceEntity u1, UserAttendanceEntity u2) -> u1.getCreatedAt()
                        .compareTo(u2.getCreatedAt()))
                .collect(Collectors.toList());
        // ソート済みの開催日リストをもとに出欠状況Mapリストを作成
        List<Map<UUID, String>> attendanceStatusMapList = new ArrayList<>();
        for (PotentialEventEntity p : potentialEventSortedList) {
            Map<UUID, String> attendanceStatusMap = p.getUserAttendanceEntitySet().stream()
                    .collect(Collectors.toMap(u -> u.getUserId(), u -> this.convertEntryFlg(u.getEntryFlg())));
            attendanceStatusMapList.add(attendanceStatusMap);
        }
        // 各参加者ごとにマップ基準でユーザ出欠DTOに変換し、リストを作成
        for (UserAttendanceEntity u : userAttendanceSortedList) {
            List<String> attendanceStatusList = new ArrayList<>();
            for (Map<UUID, String> m : attendanceStatusMapList) {
                attendanceStatusList.add(m.getOrDefault(u.getUserId(), ""));
            }
            userAttendanceDtoList.add(new UserAttendanceDto(u.getUserId(), u.getUserName(), attendanceStatusList));
        }
        return userAttendanceDtoList;
    }

    // 開催日を1件追加するメソッド
    @Transactional
    public void savePotentialEvent(EventInfoEntity eventInfo, AttendanceCheckForm attendanceCheckForm) {
        // 取得0件の場合は早期リターン
        if (eventInfo == null) {
            return;
        }
        // Entityインスタンス生成
        PotentialEventEntity pee = new PotentialEventEntity();
        // 開催日ID採番
        UUID newPotentialDateId = idGeneratorService.createPotentialDateId();
        // 逆参照をセット
        pee.setEventInfoEntity(eventInfo);
        // 各フィールドに項目値をセット
        pee.setPotentialDateId(newPotentialDateId);
        pee.setStartDateTime(attendanceCheckForm.getStartDateTime());
        pee.setEndDateTime(attendanceCheckForm.getEndDateTime());
        pee.setCreatedBy(attendanceCheckForm.getLoginUser().getUserId());
        // 開催日エンティティを1件登録
        potentialEventRepository.save(pee);

        // 取得予定情報から任意の参加者セットを取得
        Set<UserAttendanceEntity> anyUser = eventInfo.getPotentialEventEntitySet().iterator().next()
                .getUserAttendanceEntitySet();

        // ユーザ出欠エンティティの登録用(saveAll用)リスト
        List<UserAttendanceEntity> uaeList = new ArrayList<>();
        for (UserAttendanceEntity u : anyUser) {
            // Entityインスタンス生成
            UserAttendanceEntity uae = new UserAttendanceEntity();
            // 逆参照をセット
            uae.setPotentialEventEntity(pee);
            // 各フィールドに項目値をセット
            uae.setAttendanceId(idGeneratorService.createAttendanceId());
            uae.setUserId(u.getUserId());
            uae.setUserName(u.getUserName());
            if (u.getUserId().equals(attendanceCheckForm.getLoginUser().getUserId())) {
                uae.setEntryFlg("1");
            } else {
                uae.setEntryFlg("0");
            }
            uae.setCreatedBy(attendanceCheckForm.getLoginUser().getUserId());
            // saveAll用リストにユーザ出欠エンティティを追加
            uaeList.add(uae);
        }
        // ユーザ出欠エンティティをm件登録
        userAttendanceRepository.saveAll(uaeList);
    }

    // 参加者を1人追加するメソッド
    @Transactional
    public void saveUserAttendance(EventInfoEntity eventInfo, AttendanceCheckForm attendanceCheckForm) {
        // saveAll用リスト
        List<UserAttendanceEntity> uaeList = new ArrayList<>();
        // ゲストID採番
        UUID newGuestId = idGeneratorService.createGuestId();
        for (PotentialEventEntity pee : eventInfo.getPotentialEventEntitySet()) {
            // Entityインスタンス生成
            UserAttendanceEntity uae = new UserAttendanceEntity();
            // 逆参照をセット
            uae.setPotentialEventEntity(pee);
            // 各フィールドに項目値をセット
            uae.setAttendanceId(idGeneratorService.createAttendanceId());
            uae.setUserId(newGuestId);
            uae.setUserName(attendanceCheckForm.getEntryUserName() + "(暫定)");
            uae.setEntryFlg("0");
            uae.setCreatedBy(attendanceCheckForm.getLoginUser().getUserId());
            // saveAll用リストにユーザ出欠エンティティを追加
            uaeList.add(uae);
        }
        // ユーザ出欠エンティティをn件登録
        userAttendanceRepository.saveAll(uaeList);
    }

    // 開始日時~終了日時の文字列を生成するメソッド
    private String getPotentialDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        // 年月日時分秒のフォーマッタ
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd(E) HH:mm:ss", Locale.JAPANESE);
        // 開始年月日時分秒と終了年月日時分秒を結合（※終了年月日時分秒がnullの場合は""とする)
        String potentialDateRange = String.format("%s ～\n %s", startDateTime.format(formatter),
                Optional.ofNullable(endDateTime).map(dt -> dt.format(formatter)).orElse(""))
                .replaceAll("[\\s\\u3000]+$", "");// 末尾の改行を削除
        return potentialDateRange;
    }

    // ユーザの参加可否フラグをもとに、対応するステータスの文字列を取得するメソッド
    private String convertEntryFlg(String entryFlg) {
        String entrySymbol = "";
        switch (entryFlg) {
            case "0":
                entrySymbol = "ー（未入）";
                break;

            case "1":
                entrySymbol = "◯（出席）";
                break;

            case "2":
                entrySymbol = "△（保留）";
                break;

            case "3":
                entrySymbol = "✕（欠席）";
                break;
            default:
                break;
        }
        return entrySymbol;
    }
}
