package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.dto.SystemDto;
import com.hdwa.constructionJidian.core.vo.RelationCountVo;
import com.redxun.common.base.db.BaseDao;
import com.hdwa.constructionJidian.core.entity.BasicRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * w_basic_relation数据库访问层
 *
 * @author 孙率众
 */
@Mapper
public interface BasicRelationMapper extends BaseDao<BasicRelation> {

    /**
     * 根据项目id按照关系类型进行分组
     *
     * @param projectId
     * @return
     */
    List<RelationCountVo> groupByRelCode(@Param("projectId") String projectId);

    /**
     * 根据对象id获取系统
     *
     * @param objectId
     * @return
     */
    List<SystemDto> getSystemDtoByObjectId(@Param("projectId") String projectId, @Param("objectId") String objectId);
}
