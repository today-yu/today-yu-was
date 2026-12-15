package com.todayyu.application.info.usecase;

import com.todayyu.application.common.annotation.Usecase;
import com.todayyu.application.info.dto.command.AutoSelectTodayInfoCommand;
import com.todayyu.application.info.port.read.ReadInfoPort;
import com.todayyu.application.info.port.read.ReadTodayInfoPort;
import com.todayyu.application.info.port.save.SaveTodayInfoPort;
import com.todayyu.domain.info.entity.TodayInfo;
import com.todayyu.domain.info.vo.InfoCategory;
import com.todayyu.domain.info.vo.InfoId;
import com.todayyu.domain.info.vo.TodayInfoSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Usecase
@RequiredArgsConstructor
public class AutoSelectTodayInfoUsecase {
    private final ReadTodayInfoPort readTodayInfoPort;
    private final ReadInfoPort readInfoPort;
    private final SaveTodayInfoPort saveTodayInfoPort;
    
    /**
     * 대상 날짜의 '오늘의 정보'를 자동으로 선정하는 메서드
     *
     * <p> 대상 날짜에 '오늘의 정보'가 하나라도 존재하면 선정하지 않는다. </p>
     *
     * <p> 존재하지 않으면 다음 기준으로 정보 1개를 선정해 자동 선정({@link TodayInfoSource#AUTO})으로 저장한다. </p>
     *
     * <ol>
     *     <li> 카테고리: 정보가 있는 카테고리 중 한 번도 선정되지 않은 카테고리 우선, 이후 마지막 선정일이 가장 오래된 카테고리 </li>
     *     <li> 정보: 선택한 카테고리 안에서 한 번도 선정되지 않은 정보 우선, 이후 마지막 선정일이 가장 오래된 정보 </li>
     * </ol>
     *
     * <p> 선정할 카테고리나 정보가 없으면 저장하지 않고 로그를 남긴다. </p>
     *
     * @param command '오늘의 정보' 자동 선정 요청 DTO
     */
    @Transactional
    public void select(AutoSelectTodayInfoCommand command) {
        LocalDate targetDate = command.targetDate();
        
        if (readTodayInfoPort.existsByDisplayDate(targetDate)) {
            log.info("[Scheduler] 이미 '오늘의 정보'가 선정되어 자동 선정 작업을 건너뛰었습니다. (기준 날짜: {})", targetDate);
            return;
        }
        
        Optional<InfoCategory> category = readInfoPort.readLeastRecentlySelectedCategory(targetDate);
        
        if (category.isEmpty()) {
            log.info("[Scheduler] '오늘의 정보' 선정 대상 카테고리가 존재하지 않아 자동 선정 작업을 건너뛰었습니다. (기준 날짜: {})", targetDate);
            return;
        }
        
        Optional<InfoId> infoId = readInfoPort.readLeastRecentlySelectedId(category.get(), targetDate);
        
        if (infoId.isEmpty()) {
            log.info("[Scheduler] '오늘의 정보' 선정 대상 정보가 존재하지 않아 자동 선정 작업을 건너뛰었습니다. (기준 날짜: {})", targetDate);
            return;
        }
        
        TodayInfo todayInfo = TodayInfo.withoutId(targetDate, infoId.get(), TodayInfoSource.AUTO);
        saveTodayInfoPort.save(todayInfo);
    }
}
