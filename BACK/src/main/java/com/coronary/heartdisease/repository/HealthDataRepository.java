package com.coronary.heartdisease.repository;

import com.coronary.heartdisease.entity.HealthData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康数据访问层
 * 
 * @author System
 * @version 1.0.0
 */
@Repository
public interface HealthDataRepository extends JpaRepository<HealthData, String> {

    /**
     * 根据用户ID查找健康数据（分页）
     */
    Page<HealthData> findByUserIdOrderByRecordedAtDesc(String userId, Pageable pageable);

    /**
     * 根据用户ID和类型查找健康数据（分页）
     */
    Page<HealthData> findByUserIdAndTypeOrderByRecordedAtDesc(String userId, String type, Pageable pageable);

    /**
     * 根据用户ID查找最近的健康数据
     */
    @Query("SELECT hd FROM HealthData hd WHERE hd.userId = :userId ORDER BY hd.recordedAt DESC")
    List<HealthData> findLatestByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * 根据用户ID和类型查找最近的健康数据
     */
    @Query("SELECT hd FROM HealthData hd WHERE hd.userId = :userId AND hd.type = :type ORDER BY hd.recordedAt DESC")
    List<HealthData> findLatestByUserIdAndType(@Param("userId") String userId, @Param("type") String type, Pageable pageable);

    /**
     * 根据用户ID和时间范围查找健康数据
     */
    @Query("SELECT hd FROM HealthData hd WHERE hd.userId = :userId AND hd.recordedAt BETWEEN :startTime AND :endTime ORDER BY hd.recordedAt DESC")
    List<HealthData> findByUserIdAndTimeRange(@Param("userId") String userId, 
                                               @Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户健康数据数量
     */
    long countByUserId(String userId);

    /**
     * 统计用户特定类型的健康数据数量
     */
    long countByUserIdAndType(String userId, String type);
}

