package com.todayyu.application.info.port.save;

import com.todayyu.domain.info.entity.PopularInfo;

import java.util.List;

public interface SavePopularInfoPort {
    List<PopularInfo> saveAll(List<PopularInfo> popularInfos);
    void deleteAll();
}
