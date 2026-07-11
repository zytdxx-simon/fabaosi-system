package com.qinlan.module.fabaosi.service.accommodation.checkin;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.CheckinOrderDO;

import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 入住订单 Service 接口
 */
public interface CheckinOrderService {

    /**
     * 新增预定：创建预定订单，状态=PENDING，床位标记为RESERVED
     */
    Long createReservation(@Valid CheckinOrderSaveReqVO reqVO);

    /**
     * 直接入住：快速开单，状态=CHECKED_IN，床位标记为OCCUPIED
     */
    Long directCheckIn(@Valid CheckinOrderSaveReqVO reqVO);

    /**
     * 确认入住：预定转在住，状态从PENDING→CHECKED_IN
     */
    void confirmCheckIn(Long id, CheckinOrderSaveReqVO reqVO);

    /**
     * 退订：取消预定，状态从PENDING→CANCELLED，释放床位
     */
    void cancelOrder(Long id, String cancelReason);

    /**
     * 退房：办理离店，状态从CHECKED_IN→CHECKED_OUT，床位标记为DIRTY
     */
    void checkOut(Long id, CheckinOrderSaveReqVO reqVO);

    /**
     * 标记已打扫：仅改变床位状态DIRTY→VACANT
     */
    void markCleaned(Long id);

    /**
     * 编辑订单（不同状态允许修改不同字段）
     */
    void updateOrder(@Valid CheckinOrderSaveReqVO reqVO);

    /**
     * 获取订单详情（含操作流水）
     */
    CheckinOrderRespVO getOrderDetail(Long id);

    /**
     * 分页查询订单列表
     */
    PageResult<CheckinOrderRespVO> getOrderPage(CheckinOrderPageReqVO reqVO);

    /**
     * 批量导出订单
     */
    void exportOrders(CheckinOrderPageReqVO reqVO, HttpServletResponse response) throws IOException;

    /**
     * 暂时离寺：将关联的床位占用记录状态改为暂时离寺
     */
    void temporaryLeave(Long orderId);

    /**
     * 返回寺庙：将关联的床位占用记录状态从暂时离寺恢复为在住
     */
    void returnFromLeave(Long orderId);

    /**
     * 查询可调换的床位列表（通过订单ID查找关联占用记录后查询）
     */
    List<Map<String, Object>> getSwapAvailableBeds(Long orderId);

    /**
     * 调换床位（通过订单ID查找关联占用记录后执行调换，并同步更新订单的bedId/bedDesc）
     */
    void swapBed(Long orderId, Long targetBedId);

    /**
     * 批量导入入住人员（从Excel读取当前在住人员信息，写入床位占用、订单等表）
     * @return 导入结果描述（成功X条，失败Y条）
     */
    String batchImport(MultipartFile file) throws IOException;

    /**
     * 删除已退房订单（仅允许删除CHECKED_OUT状态的订单）
     */
    void deleteCheckedOutOrder(Long orderId);

    /**
     * 查询指定床位的活跃预定订单（status=RESERVED）
     * @return 预定订单信息，无则返回null
     */
    CheckinOrderDO getActiveReservationByBedId(Long bedId);

    /**
     * 获取所有有床位分配的活跃住宿人员（已预定、在住）
     * 用于消息发送目标筛选
     */
    List<CheckinOrderRespVO> getActiveOccupants();

}
