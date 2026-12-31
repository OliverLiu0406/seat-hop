package com.seathop.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("route_stops")
public class RouteStop {
    @TableId(type = IdType.INPUT)
    private Long routeId;
    private Long stopId;
    private Integer sequence;
    private Integer minutesFromStart;
}
