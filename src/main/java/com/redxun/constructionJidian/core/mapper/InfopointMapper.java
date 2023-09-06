package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.dto.AllInfopointDto;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 信息点定义表数据库访问层
 */
@Mapper
public interface InfopointMapper extends BaseDao<Infopoint> {

    /**
     * 根据条件查询信息点和已绑定点位列表
     *
     * @param allInfopointDto
     * @return
     */
    List<BasicObjectParamVo> queryAllPoint(AllInfopointDto allInfopointDto);

    /**
     * 根据条件查询信息点和已绑定点位数量
     *
     * @param allInfopointDto
     * @return
     */
    Integer countAllPoint(AllInfopointDto allInfopointDto);
}
