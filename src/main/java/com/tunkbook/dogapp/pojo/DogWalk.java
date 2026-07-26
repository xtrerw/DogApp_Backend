package com.tunkbook.dogapp.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("dogapp_db.dog_walks")
public class DogWalk {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long dogId;
    private Long userId;
    //开始结束时间
    private OffsetDateTime startedAt;
    private OffsetDateTime endedAt;
    //距离和时间
    private Integer distanceMeters;
    private Integer durationSeconds;
    //路线图
    private String trackLine;
    private OffsetDateTime createdAt;
}
