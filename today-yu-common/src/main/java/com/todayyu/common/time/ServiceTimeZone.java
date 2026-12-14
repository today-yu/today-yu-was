package com.todayyu.common.time;

import java.time.ZoneId;

public final class ServiceTimeZone {
    public static final String ID = "Asia/Seoul";
    
    public static final ZoneId ZONE_ID = ZoneId.of(ID);
    
    private ServiceTimeZone() { }
}
