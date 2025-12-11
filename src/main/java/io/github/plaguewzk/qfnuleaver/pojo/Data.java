package io.github.plaguewzk.qfnuleaver.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@lombok.Data
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
public class Data {
    private String id;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime time;
    private String name;
    private String stuId;
    private String type;
    private String isLeave;
    private String reason;
    private String description;
    private String destination;
    private LocalDate startTime;
    private LocalDate endTime;
    private String classPeriod;
    private String state;
    private String teacher;
}
