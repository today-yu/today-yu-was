package com.todayyu.application.info.dto.command;

import java.time.LocalDate;

public record RefreshPopularInfosCommand(
        LocalDate baseDate
) {
}
