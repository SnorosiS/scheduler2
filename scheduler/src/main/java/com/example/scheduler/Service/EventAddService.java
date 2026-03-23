package com.example.scheduler.Service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.scheduler.DTO.UserDto;
import com.example.scheduler.Entity.EventInfoEntity;
import com.example.scheduler.Entity.PotentialEventEntity;
import com.example.scheduler.Entity.UserAttendanceEntity;
import com.example.scheduler.Form.EventAddForm;
import com.example.scheduler.Repository.EventInfoRepository;
import com.example.scheduler.Repository.PotentialEventRepository;
import com.example.scheduler.Repository.UserAttendanceRepository;

@Transactional
@Service
public class EventAddService {

    @Autowired
    private IdGeneratorService idGeneratorService;

    @Autowired
    private EventInfoRepository eventInfoRepository;

    @Autowired
    private PotentialEventRepository potentialEventRepository;

    @Autowired
    private UserAttendanceRepository userAttendanceRepository;

    // 新規フォームを作成するメソッド
    public EventAddForm createEmptyForm(UserDto loginUser, UUID eventId) {
        EventAddForm eaf = new EventAddForm();
        eaf.setLoginUser(loginUser);
        eaf.setEventId(eventId);
        return eaf;
    }

    // 予定を登録するメソッド
    public void registerEvent(EventAddForm form) {
        EventInfoEntity eventInfo = toEventInfoEntity(form);
        eventInfoRepository.save(eventInfo);

        PotentialEventEntity potentialEvent = toPotentialEventEntity(form, eventInfo);
        potentialEventRepository.save(potentialEvent);

        UserAttendanceEntity userAttendance = toUserAttendanceEntity(form, potentialEvent);
        userAttendanceRepository.save(userAttendance);
    }

    // 予定情報エンティティに変換
    private EventInfoEntity toEventInfoEntity(EventAddForm form) {
        EventInfoEntity entity = new EventInfoEntity();
        entity.setEventId(form.getEventId());
        entity.setEventTitle(form.getEventTitle());
        entity.setOutline(form.getOutline());
        entity.setCreatedBy(form.getLoginUser().getUserId());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setDeleteFlg(false);
        return entity;
    }

    // 開催日エンティティに変換
    private PotentialEventEntity toPotentialEventEntity(EventAddForm form, EventInfoEntity eventInfo) {
        PotentialEventEntity pe = new PotentialEventEntity();
        pe.setPotentialDateId(idGeneratorService.createPotentialDateId());
        pe.setEventInfoEntity(eventInfo);
        pe.setStartDateTime(form.getStartDateTime());
        pe.setEndDateTime(form.getEndDateTime());
        pe.setCreatedBy(form.getLoginUser().getUserId());
        return pe;
    }

    // ユーザ出欠エンティティに変換
    private UserAttendanceEntity toUserAttendanceEntity(EventAddForm form, PotentialEventEntity potentialEvent) {
        UserAttendanceEntity ua = new UserAttendanceEntity();
        ua.setAttendanceId(idGeneratorService.createAttendanceId());
        ua.setPotentialEventEntity(potentialEvent);
        ua.setUserId(form.getLoginUser().getUserId());
        ua.setUserName(form.getLoginUser().getUserName());
        ua.setEntryFlg("1");
        ua.setCreatedBy(form.getLoginUser().getUserId());
        return ua;
    }
}
