package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.dto.AllInfoPointDto;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 信息点定义表数据库访问层
 *
 * @author 孙率众
 */
@Mapper
public interface InfoPointMapper extends BaseDao<InfoPoint> {

    /**
     * 根据条件查询信息点和已绑定点位列表
     *
     * @param allInfoPointDto
     * @return
     */
    List<BasicObjectParamVo> queryAllPoint(AllInfoPointDto allInfoPointDto);

    /**
     * 根据条件查询信息点和已绑定点位数量
     *
     * @param allInfoPointDto
     * @return
     */
    Integer countAllPoint(AllInfoPointDto allInfoPointDto);
}
