package com.qinlan.module.fabaosi.service.accommodation.roombusiness;

import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.DailyStatsSummaryVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.ResidentInfoVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.RoomBusinessDetailVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 房间业务管理 Service
 */
public interface RoomBusinessService {

    /** 获取月度日历统计（某年月的每日汇总） */
    List<DailyStatsSummaryVO> getMonthlyStats(int year, int month);

    /** 获取某天的实时统计（今天则实时计算，非今天从快照取） */
    DailyStatsSummaryVO getDailyStats(LocalDate date);

    /** 获取某天的房间列表（可按状态过滤） */
    List<RoomBusinessDetailVO> getRoomListByDate(LocalDate date, String status);

    /** 退房操作（床位 OCCUPIED → DIRTY），同步更新入住订单 */
    void checkOutBed(Long bedId, LocalDateTime checkOutTime, String remark);

    /** 打扫完成（床位 DIRTY → VACANT），同步更新入住订单 */
    void markBedCleaned(Long bedId);

    /** 入住操作（床位 VACANT → OCCUPIED），同步创建入住订单 */
    void checkInBed(Long bedId, Long residentId, String residentName, LocalDateTime checkInTime, LocalDateTime expectedCheckOutTime, String remark);

    /** 退订操作（床位 RESERVED → VACANT） */
    void cancelReservation(Long bedId);

    /** 已预订房入住（床位 RESERVED → OCCUPIED） */
    void reservedCheckIn(Long bedId);

    /** 查询指定时间段和性别的空闲床位，excludeResidentId 为该人员自己的预定不视为冲突 */
    List<Map<String, Object>> getAvailableBeds(LocalDateTime startDate, LocalDateTime endDate, String gender, Long excludeResidentId);

    /** 预定床位 */
    void reserveBed(Long bedId, LocalDateTime startDate, LocalDateTime endDate, String residentName, String residentGender, String remark);

    /** 生成每日快照（定时任务调用） */
    void generateDailySnapshot(LocalDate date);

    /** 计算实时房间状态（基于床位聚合） */
    String computeRoomStatus(Long roomId);

    /** 实时导出住宿明细Excel */
    void exportAccommodationDetail(HttpServletResponse response) throws IOException;

    /**
     * 导出住宿人员Excel
     */
    void exportResidents(HttpServletResponse response) throws IOException;

    /**
     * 按人员类别获取在住人员列表
     * @param categoryType 类别类型：MALE_MONK-出家男众, FEMALE_MONK-出家女众, MALE_LAITY-在家男众, FEMALE_LAITY-在家女众, TEMPORARY_LEAVE-暂时离寺
     */
    List<ResidentInfoVO> getResidentsByCategory(String categoryType);

}
