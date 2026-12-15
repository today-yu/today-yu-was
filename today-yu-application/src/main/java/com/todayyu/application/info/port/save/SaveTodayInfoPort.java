package com.todayyu.application.info.port.save;

import com.todayyu.domain.info.entity.TodayInfo;

public interface SaveTodayInfoPort {
    void save(TodayInfo todayInfo);
}
