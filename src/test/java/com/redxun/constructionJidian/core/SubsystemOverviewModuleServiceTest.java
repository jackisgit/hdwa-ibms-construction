package com.redxun.constructionJidian.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.redxun.common.base.search.QueryFilter;
import com.redxun.common.ribbon.annotation.EnableFeignInterceptor;
import com.redxun.constructionJidian.core.entity.SubsystemOverviewModule;
import com.redxun.constructionJidian.core.service.SubsystemOverviewModuleServiceImpl;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;

/**
 * SubsystemOverviewModule服务测试用例
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@EnableFeignInterceptor
@EnableFeignClients
public class SubsystemOverviewModuleServiceTest {

    @Resource
    SubsystemOverviewModuleServiceImpl subsystemOverviewModuleService;

    /**
     * 测试获取记录
     */
    @Test
    public void testGet() {
        String id = "1001";
        SubsystemOverviewModule subsystemOverviewModule = subsystemOverviewModuleService.get(id);
        Assert.assertNotNull(subsystemOverviewModule);
    }

    /**
     * 测试获取所有记录
     */
    @Test
    public void testGetAll() {
        List<SubsystemOverviewModule> list = subsystemOverviewModuleService.getAll();
        Assert.assertTrue(list.size() > 0);
    }

    /**
     * 测试按条件进行过滤并分页返回
     */
    @Test
    public void testQueryAll() {
        QueryFilter filter = new QueryFilter();
        filter.addQueryParam("Q_name__S_LK", "表单");
        IPage<SubsystemOverviewModule> page = subsystemOverviewModuleService.query(filter);
        Assert.assertTrue(page.getRecords().size() > 0);
    }

    /**
     * 查询添厍
     */
    @Test
    public void testAddAndUpdate() {
    }

    /**
     * 测试删除记录
     */
    @Test
    public void testDel() {
        String id = "1200733561548824578";
        subsystemOverviewModuleService.delete(id);
    }

}
