package com.coronary.heartdisease.repository;

import com.coronary.heartdisease.entity.HealthReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 健康提醒数据访问层
 * 
 * @author System
 * @version 1.0.0
 */
@Repository
public interface HealthReminderRepository extends JpaRepository<HealthReminder, String> {

    /**
     * 根据用户ID和日期查找提醒列表
     */
    List<HealthReminder> findByUserIdAndDateOrderByScheduledTimeAsc(String userId, LocalDate date);

    /**
     * 根据用户ID查找今日提醒
     */
    @Query("SELECT h FROM HealthReminder h WHERE h.userId = :userId AND h.date = CURRENT_DATE ORDER BY h.scheduledTime ASC")
    List<HealthReminder> findTodayRemindersByUserId(@Param("userId") String userId);

    /**
     * 统计用户完成的提醒数量
     */
    long countByUserIdAndCompletedTrue(String userId);

    /**
     * 根据用户ID和类型查找提醒
     */
    List<HealthReminder> findByUserIdAndType(String userId, String type);
}
