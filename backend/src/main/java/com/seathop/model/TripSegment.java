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
@TableName("trip_segments")
public class TripSegment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tripId;
    private Long fromStopId;
    private Long toStopId;
    private Integer sequence;
    private Integer remainingSeats;
    private LocalDateTime departsAt;
    private LocalDateTime arrivesAt;
}
