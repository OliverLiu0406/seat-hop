package com.seathop.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("trips")
public class Trip {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long timetableEntryId;
    private Long driverId;
    private Integer capacity;
    private LocalDate serviceDate;
    private TripStatus status;
    private String cancelReason;
    private Long routeId;
    private LocalTime departureTime;
    private LocalDateTime createdAt;
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
