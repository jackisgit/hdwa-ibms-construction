package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.ExpressionDto;
import com.redxun.constructionJidian.core.entity.Expression;
import com.redxun.constructionJidian.core.mapper.ExpressionMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.UUID;

/**
 * @author abao
 * @since 2024/1/4
 * 计算表达式服务
 */
@Slf4j
@Service
public class ExpressionServiceImpl extends SuperServiceImpl<ExpressionMapper, Expression> implements BaseService<Expression> {

    @Resource
    private ExpressionMapper expressionMapper;

    @Override
    public BaseDao<Expression> getRepository() {
        return expressionMapper;
    }

    @Resource(name = "iepcKafkaTemplate")
    private KafkaTemplate iepcKafkaTemplate;


    /**
     * 分页查询表达式列表
     *
     * @param expressionDto
     * @return
     */
    public IPage<Expression> listPage(ExpressionDto expressionDto) {
        JSONObject params = expressionDto.getParams();
        String expressionName = params.getString("expressionName");
        return super.page(new Page<>(expressionDto.getPageNo(), expressionDto.getPageSize()), new QueryWrapper<Expression>().lambda()
                .eq(Expression::getProjectId, params.getString("projectId"))
                .like(StringUtils.isNotBlank(expressionName), Expression::getExpressionName, expressionName));
    }


    /**
     * 获取输出变量名
     *
     * @param expressionDto
     * @return
     */
    public String getOutputVariable(ExpressionDto expressionDto) {
        //获取当前项目最大的变量名
        Expression expression = super.getOne(new QueryWrapper<Expression>().lambda()
                .eq(Expression::getProjectId, expressionDto.getProjectId())
                .orderByDesc(Expression::getOutputVariable)
                .last("LIMIT 1")
        );
        String str = "OutPut-";
        if (expression == null) {
            str += "001";
        } else {
            int number = Integer.parseInt(expression.getOutputVariable().substring(expression.getOutputVariable().indexOf("-") + 1)) + 1;
            DecimalFormat decimalFormat = new DecimalFormat("000");
            str += decimalFormat.format(number);
        }
        return str;
    }


    /**
     * 保存修改表达式
     *
     * @param expressionDto
     * @return
     */
    public JsonResult<Boolean> saveAndUpdate(ExpressionDto expressionDto) {
        Expression expression = new Expression();
        BeanUtils.copyProperties(expressionDto, expression);
        //变量值
        expression.setVariable(expressionDto.getVariable().toJSONString());
        //新增
        if (StringUtils.isEmpty(expression.getId())) {
            expression.setId(String.valueOf(UUID.randomUUID()).replaceAll("-", ""));
            //检查输出变量名是否重复
            int count = super.count(new QueryWrapper<Expression>().lambda()
                    .eq(Expression::getProjectId, expressionDto.getProjectId())
                    .eq(Expression::getOutputVariable, expression.getOutputVariable())
            );
            if (count >= 1) {
                return new JsonResult<>(false, false, "输出变量名已被使用，请重新添加");
            }
        }

        //发送到同步程序
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("outParamId", expression.getOutputVariable());
            jsonObject.put("formula", expression.getExpressionValue());
            JSONObject variable = new JSONObject();
            expressionDto.getVariable().forEach(o -> {
                Map j = (Map) o;
                variable.put((String) j.get("name"), j.get("value"));
            });
            jsonObject.put("variable", variable);
            //0删除，1新增或修改
            jsonObject.put("type", 1);

            send(expression.getProjectId(), jsonObject);
            boolean flag = super.saveOrUpdate(expression);
            return new JsonResult<>(true, flag, "");
        } catch (Exception e) {
            log.error("同步计算表达式到边端数据异常", e);
            return new JsonResult<>(false, false, "同步计算表达式出现异常");
        }
    }

    /**
     * 删除计算表达式
     *
     * @param id
     * @return
     */
    public JsonResult<Boolean> delete(String id) {
        Expression expression = super.getById(id);
        if (expression == null) {
            return new JsonResult<>(false, false, "id不存在");
        }
        try {
            //0删除，1新增或修改
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("outParamId", expression.getOutputVariable());
            jsonObject.put("type", 0);
            send(expression.getProjectId(), jsonObject);

            boolean flag = super.removeById(id);
            return new JsonResult<>(true, flag, "");
        } catch (Exception e) {
            log.error("同步表达式到边端出现异常", e);
            return new JsonResult<>(false, false, "同步表达式到边端出现异常");
        }
    }

    /**
     * 发送消息
     *
     * @param projectId
     * @param jsonObject
     */
    private void send(String projectId, JSONObject jsonObject) {
        ListenableFuture<SendResult<String, String>> future = iepcKafkaTemplate.send(projectId + "_iepc_sync_expression", JSONObject.toJSONString(jsonObject));
        future.addCallback(okResult -> log.info("同步计算表达式到边端数据成功，offset:{} ", okResult.getRecordMetadata().offset()),
                failResult -> log.error("同步计算表达式到边端数据失败:{} ", failResult.getMessage()));
    }

}
