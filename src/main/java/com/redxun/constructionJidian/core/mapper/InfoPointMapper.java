package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.dto.BasicObjectParamInfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointObjectParamDto;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 信息点定义表数据库访问层
 *
 * @author 孙率众
 */
@Mapper
public interface InfoPointMapper extends BaseDao<InfoPoint> {

    /**
     * 根据条件查询信息点列表
     *
     * @param allInfoPointDto
     * @return
     */
    List<InfoPoint> queryByInfoPointDto(InfoPointDto allInfoPointDto);

    /**
     * 根据条件统计信息点列表
     *
     * @param allInfoPointDto
     * @return
     */
    int countByInfoPointDto(InfoPointDto allInfoPointDto);

    /**
     * 根据条件查询信息点id
     *
     * @param allInfoPointDto
     * @return
     */
    List<String> queryIdByInfoPointDto(InfoPointDto allInfoPointDto);

    /**
     * 根据条件查询信息点编码
     *
     * @param allInfoPointDto
     * @return
     */
    List<String> queryCodeByInfoPointDto(InfoPointDto allInfoPointDto);

    /**
     * 获取InfoPointBasicObjectParamDto
     *
     * @param infoPointObjectParamDto
     * @return
     */
    List<InfoPointBasicObjectParamDto> getInfoPointBasicObjectParamDto(InfoPointObjectParamDto infoPointObjectParamDto);

    /**
     * 获取BasicObjectParamInfoPointDto
     *
     * @param projectId
     * @param objectId
     * @param code
     * @return
     */
    List<BasicObjectParamInfoPointDto> getBasicObjectParamInfoPointDto(
            @Param("projectId") String projectId, @Param("objectId") String objectId, @Param("code") String code);
}
