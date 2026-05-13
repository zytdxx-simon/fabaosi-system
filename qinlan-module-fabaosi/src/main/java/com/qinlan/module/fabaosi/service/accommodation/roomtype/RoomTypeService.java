package com.qinlan.module.fabaosi.service.accommodation.roomtype;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypeSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomTypeDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 住宿住房类型 Service
 */
public interface RoomTypeService {

    /**
     * 创建住房类型
     */
    Long createRoomType(@Valid RoomTypeSaveReqVO reqVO);

    /**
     * 更新住房类型
     */
    void updateRoomType(@Valid RoomTypeSaveReqVO reqVO);

    /**
     * 删除住房类型（校验是否有关联楼栋）
     */
    void deleteRoomType(Long id);

    /**
     * 批量删除住房类型
     */
    void deleteRoomTypeList(List<Long> ids);

    /**
     * 获得住房类型
     */
    RoomTypeDO getRoomType(Long id);

    /**
     * 获得住房类型分页
     */
    PageResult<RoomTypeDO> getRoomTypePage(RoomTypePageReqVO reqVO);

    /**
     * 校验住房类型是否存在
     */
    RoomTypeDO validateRoomTypeExists(Long id);

}
