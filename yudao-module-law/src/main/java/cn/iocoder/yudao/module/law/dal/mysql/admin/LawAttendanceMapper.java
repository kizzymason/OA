package cn.iocoder.yudao.module.law.dal.mysql.admin;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawAttendanceDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 考勤签到 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawAttendanceMapper extends BaseMapperX<LawAttendanceDO> {

    default LawAttendanceDO selectByUserIdAndDate(Long userId, LocalDate attendanceDate) {
        return selectOne(LawAttendanceDO::getUserId, userId,
                LawAttendanceDO::getAttendanceDate, attendanceDate);
    }

    default PageResult<LawAttendanceDO> selectPage(PageParam pageParam, Long userId, Integer attendanceStatus,
                                                   LocalDate[] attendanceDate, Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawAttendanceDO>()
                .eqIfPresent(LawAttendanceDO::getUserId, userId)
                .eqIfPresent(LawAttendanceDO::getAttendanceStatus, attendanceStatus)
                .eqIfPresent(LawAttendanceDO::getOfficeId, officeId)
                .betweenIfPresent(LawAttendanceDO::getAttendanceDate, attendanceDate)
                .orderByDesc(LawAttendanceDO::getAttendanceDate));
    }

    default List<LawAttendanceDO> selectListByDateRange(LocalDate startDate, LocalDate endDate, Long userId) {
        return selectList(new LambdaQueryWrapperX<LawAttendanceDO>()
                .eqIfPresent(LawAttendanceDO::getUserId, userId)
                .betweenIfPresent(LawAttendanceDO::getAttendanceDate, startDate, endDate)
                .orderByAsc(LawAttendanceDO::getAttendanceDate));
    }

}
