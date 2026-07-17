package com.tunkbook.dogapp.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("dog_members")
public class DogMember {
    @TableId(value = "id", type=IdType.AUTO)
    private Long id;
    private Long userId;
    private Long dogId;
    private String role="OWNER";
}
