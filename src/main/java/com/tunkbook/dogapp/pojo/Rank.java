package com.tunkbook.dogapp.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("walk_rank_rules")
public class Rank {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("rank_code")
    private String rankCode;
    @TableField("rank_name")
    private String rankName;
    @TableField("rank_img_url")
    private String rankImgUrl;

    @TableField("min_distance_meters")
    private Integer minDistanceMeters;
    @TableField("max_distance_meters")
    private Integer maxDistanceMeters;

    @TableField("sort_order")
    private Integer sortOrder;
}
