package com.tunkbook.dogapp.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("dogapp_db.users")
public class User {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("email")
    private String email;

    @TableField("email_verified")
    private Boolean emailVerified;

    @TableField("password_hash")
    private String passwordHash;

    @TableField("name")
    private String name;

    @TableField("avatar_url")
    private String avatarUrl;

    @TableField("google_sub")
    private String googleSub;

    @TableField("auth_provider")
    private String authProvider;

    @TableField("role")
    private String role;

    @TableField("enabled")
    private Boolean enabled;

    @TableField("created_at")
    private OffsetDateTime createdAt;

    @TableField("updated_at")
    private OffsetDateTime updatedAt;

    @TableField("last_login_at")
    private OffsetDateTime lastLoginAt;
}
