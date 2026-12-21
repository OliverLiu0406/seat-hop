package com.seathop.model;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("bookings")
public class Booking {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String requestKey;
    private Long passengerId;
    private Long tripId;
    private Long boardingStopId;
    private Long dropOffStopId;
    private LocalDateTime createdAt;
    private Integer seats;
    private BookingStatus status;
}
