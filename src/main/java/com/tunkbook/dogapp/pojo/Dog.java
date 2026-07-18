package com.tunkbook.dogapp.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("dogs")
public class Dog {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    private String breed;

    private String gender;

    private String dogType;

    private String avatarUrl;

    private LocalDate estimatedBirthDate;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}
