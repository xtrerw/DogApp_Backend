package com.tunkbook.dogapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tunkbook.dogapp.dto.WalkRouteDto;
import com.tunkbook.dogapp.pojo.DogWalk;
import org.apache.ibatis.annotations.*;

import java.time.OffsetDateTime;
import java.util.List;

@Mapper
public interface DogWalkMapper extends BaseMapper<DogWalk> {

    @Insert("""
        INSERT INTO dogapp_db.dog_walks (
            dog_id,
            user_id,
            started_at,
            ended_at,
            distance_meters,
            duration_seconds,
            track_line,
            created_at
        )
        VALUES (
            #{dogId},
            #{userId},
            #{startedAt},
            #{endedAt},
            #{distanceMeters},
            #{durationSeconds},
            ST_SetSRID(ST_GeomFromGeoJSON(#{trackLine}), 4326),
            #{createdAt}
        )
    """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertWithTrackLine(DogWalk dogWalk);

    @Select("""
    SELECT
        started_at AS "startedAt",
        ended_at AS "endedAt",
        ST_AsGeoJSON(track_line) AS "trackLine"
    FROM dogapp_db.dog_walks
    WHERE dog_id = #{dogId}
      AND user_id = #{userId}
      AND started_at >= #{todayStart}
      AND started_at < #{tomorrowStart}
    ORDER BY started_at ASC
""")
    List<WalkRouteDto> selectTodayWalkRoutes(
            @Param("dogId") Long dogId,
            @Param("userId") Long userId,
            @Param("todayStart") OffsetDateTime todayStart,
            @Param("tomorrowStart") OffsetDateTime tomorrowStart
    );
}
