package com.hdwa.constructionJidian.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hdwa.constructionJidian.Exception.CustomException;
import com.hdwa.constructionJidian.constants.Constant;
import com.hdwa.constructionJidian.constants.RelationModelEnum;
import com.hdwa.constructionJidian.core.dto.ObjectDto;
import com.hdwa.constructionJidian.core.dto.SystemDto;
import com.hdwa.constructionJidian.core.entity.BasicRelation;
import com.hdwa.constructionJidian.core.entity.ConstructionMapping;
import com.hdwa.constructionJidian.core.feignHandlder.EquipmentClientHandler;
import com.hdwa.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.hdwa.constructionJidian.core.feignHandlder.SpaceInfoClientHandler;
import com.hdwa.constructionJidian.core.mapper.BasicRelationMapper;
import com.hdwa.constructionJidian.core.util.FileUtil;
import com.hdwa.constructionJidian.core.vo.RelationCountVo;
import com.hdwa.constructionJidian.core.vo.RelationDetailVo;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.tool.IdGenerator;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static com.hdwa.constructionJidian.constants.RelationModelEnum.EQ2SP;
import static com.hdwa.constructionJidian.constants.RelationModelEnum.SY2EQ;

/**
 * [w_basic_relation]业务服务类
 */
@Slf4j
@Service
public class BasicRelationServiceImpl extends SuperServiceImpl<BasicRelationMapper, BasicRelation> implements BaseService<BasicRelation> {

    public static final String SPACE_ID_LIST = "spaceIdList";
    public static final String EQUIP_ID_LIST = "equipIdList";
    /**
     * 主对象需要判断是否重复
     */
    static List<String> listObject = Arrays.asList(RelationModelEnum.EQ2BD.getRelCode(), RelationModelEnum.EQ2FL.getRelCode(), EQ2SP.getRelCode());
    /**
     * 从对象需要判断是否重复
     */
    static List<String> listTo = Arrays.asList(RelationModelEnum.BD2FL.getRelCode(), RelationModelEnum.BD2SP.getRelCode(), RelationModelEnum.FL2SP.getRelCode(), RelationModelEnum.SY2EQ.getRelCode());
    @Resource
    SpaceInfoClientHandler spaceInfoClientHandler;
    @Resource
    EquipmentClientHandler equipmentClientHandler;
    @Resource
    private BasicRelationMapper basicRelationMapper;
    @Resource
    private SpaceClientFeignHandler spaceClientFeignHandler;

    private Lazy<MpObjectServiceImpl> mpObjectService;

    @Resource
    private ConstructionMappingServiceImpl constructionMappingService;

    @Override
    public BaseDao<BasicRelation> getRepository() {
        return basicRelationMapper;
    }

    @Autowired
    public BasicRelationServiceImpl(@org.springframework.context.annotation.Lazy MpObjectServiceImpl mpObjectService) {
        this.mpObjectService = Lazy.of(mpObjectService);
    }

    @Value("${exRedExePool:4}")
    private Integer exRedExePool;

    private ExecutorService executor;

    @PostConstruct
    public void init() {
        executor = new ThreadPoolExecutor(
                exRedExePool, exRedExePool * 2, 30, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(10000),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 保存关系信息且编辑中台所属系统
     *
     * @param entity
     */
    @GlobalTransactional(rollbackFor = Exception.class)
    public void saveAll(BasicRelation entity) {
        if (EQ2SP.getRelCode().equals(entity.getRelCode())) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(Constant.SYSTEM, Constant.JIDIAN);
            List<String> list = new ArrayList<>();
            list.add(entity.getObjTo());
            jsonObject.put(SPACE_ID_LIST, list);
            spaceInfoClientHandler.addSpaceBelongSystem(jsonObject);
        } else if (SY2EQ.getRelCode().equals(entity.getRelCode())) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(Constant.SYSTEM, Constant.JIDIAN);
            List<String> list = new ArrayList<>();
            list.add(entity.getObjTo());
            jsonObject.put(EQUIP_ID_LIST, list);
            equipmentClientHandler.addEquipmentBelongSystem(jsonObject);
        }
        this.saveOrUpdate(entity);
    }

    /**
     * 根据项目id按照关系类型进行分组
     *
     * @param projectId
     * @return
     */
    public List<RelationCountVo> groupByRelCode(String projectId) {
        List<RelationCountVo> list = basicRelationMapper.groupByRelCode(projectId);
        return list;
    }

    /**
     * 根据关系类型获取列表
     *
     * @param projectId 项目id
     * @param relCode   关系类型
     * @return
     */
    public List<RelationDetailVo> listByProjectIdAndRelCode(String projectId, String relCode, String objFrom, String objTo) {

        long t1 = System.currentTimeMillis();
        List<RelationDetailVo> data = new ArrayList<>();
        //查询项目构建-机电（本项目）的对象数据
        List<BasicRelation> list = list(new QueryWrapper<BasicRelation>()
                .select(("ID_, PROJECT_ID_, REL_CODE_, OBJ_FROM_, OBJ_TO_"))
                .lambda().eq(StringUtils.isNotBlank(projectId), BasicRelation::getProjectId, projectId)
                .eq(StringUtils.isNotBlank(relCode), BasicRelation::getRelCode, relCode)
                .eq(StringUtils.isNotBlank(objFrom), BasicRelation::getObjFrom, objFrom)
                .eq(StringUtils.isNotBlank(objTo), BasicRelation::getObjTo, objTo)
                .eq(BasicRelation::getStatus, 0)
        );
        log.warn("导出关系数据-t1用时：" + (System.currentTimeMillis() - t1) / 1000.0 + "秒");

        long t2 = System.currentTimeMillis();
        if (!CollectionUtils.isEmpty(list)) {
            data.addAll(basicRelation2RelationDetailVo(list));
        }
        log.warn("导出关系数据-t2用时：" + (System.currentTimeMillis() - t2) / 1000.0 + "秒");

        long t3 = System.currentTimeMillis();
        Map<String, String> map = new HashMap<>(16);
        map.put(Constant.JD_PROJECT_ID, projectId);
        String classCode = "";
        String[] splitRelCode = relCode.split("2");
        Set<String> oneSet = new HashSet<>();
        Set<String> twoSet = new HashSet<>();
        if (splitRelCode.length == 2) {
            classCode = buildClassCodeAndConstructionTypeSet(splitRelCode[0], classCode, oneSet);
            classCode = buildClassCodeAndConstructionTypeSet(splitRelCode[1], classCode, twoSet);
            if (!com.redxun.common.tool.StringUtils.isEmpty(classCode)) {
                if (classCode.endsWith(",")) {
                    classCode = classCode.substring(0, classCode.length() - 1);
                }
                map.put(Constant.CLASS_CODE, classCode);
            }
            Iterator<String> oneIterator = oneSet.iterator();
            Iterator<String> twoIterator = twoSet.iterator();
            StringBuilder newRelCode = new StringBuilder();
            while (oneIterator.hasNext()) {
                String one = oneIterator.next();
                while (twoIterator.hasNext()) {
                    String two = twoIterator.next();
                    newRelCode.append(one).append("2").append(two).append(",");
                }
            }
            relCode = newRelCode.substring(0, newRelCode.length() - 1);
        }
        log.warn("导出关系数据-t3用时：" + (System.currentTimeMillis() - t3) / 1000.0 + "秒");

        long t4 = System.currentTimeMillis();
        map.put(Constant.TYPE, relCode);
        List<Map<String, Object>> dataList;
        try {
            dataList = spaceClientFeignHandler.getSpacerRelationListByJdId(map);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return data;
        }
        data.addAll(object2RelationDetailVo(dataList));
        log.warn("导出关系数据-t4用时：" + (System.currentTimeMillis() - t4) / 1000.0 + "秒");
        return data;
    }

    /**
     * excel导入
     *
     * @param file 文件
     * @throws Exception
     */
    public JsonResult importExcel(MultipartFile file, String projectId) {
        // 先将excel数据转换为list集合数据
        List<RelationDetailVo> list = FileUtil.importExcel(file, 1, 1, RelationDetailVo.class);
        if (CollectionUtils.isEmpty(list)) {
            return JsonResult.Fail("Excel数据为空，excel转化失败！");
        }
        int size = list.size();
        log.info("从Excel导入数据到数据库的数量为 ：{}", size);
        // 申请提示返回对象
        StringBuffer lastMsg = new StringBuffer();
        lastMsg.append("共计【" + size + "】条！");

        // 当前行索引
        int successIndex = 0;

        for (RelationDetailVo relationDetailVo : list) {
            RelationModelEnum relationModelEnum = RelationModelEnum.getRelationByRelName(relationDetailVo.getRelCode());
            String relCode = ObjectUtils.isEmpty(relationModelEnum) ? relationDetailVo.getRelCode() : relationModelEnum.getRelCode();
            BasicRelation basicRelation = this.getOne(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, projectId)
                    .eq(BasicRelation::getRelCode, relCode).eq(BasicRelation::getObjFrom, relationDetailVo.getObjFrom())
                    .eq(BasicRelation::getObjTo, relationDetailVo.getObjTo()));
            if (ObjectUtils.isEmpty(basicRelation)) {
                basicRelation = new BasicRelation();
                BeanUtils.copyProperties(relationDetailVo, basicRelation);
                basicRelation.setId(IdGenerator.getIdStr());
                basicRelation.setRelCode(relCode);
                basicRelation.setProjectId(projectId);
            } else {
                basicRelation.setStatus(0);
            }
            saveAll(basicRelation);
            successIndex++;
        }
        lastMsg.append("注：导入失败【" + (list.size() - successIndex) + "】条！导入成功【" + successIndex + "】条！");
        return JsonResult.Success(lastMsg.toString());
    }

    /**
     * 关系转RelationDetailVo数组
     *
     * @param list
     * @return
     */
    public List<RelationDetailVo> basicRelation2RelationDetailVo(List<BasicRelation> list) {
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        List<RelationDetailVo> data = Collections.synchronizedList(new ArrayList<>());
        MpObjectServiceImpl.OBJECT_ID_CACHE = new ConcurrentHashMap<>(16);
        List<CompletableFuture<Void>> futures = list.stream()
                .map(basicRelation -> CompletableFuture.runAsync(() -> {
                    data.add(getRelationDetailVo(basicRelation));
                }, executor)).collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return data;
    }

    /**
     * 中台对象转RelationDetailVo数组
     *
     * @param list
     * @return
     */
    public List<RelationDetailVo> object2RelationDetailVo(List<Map<String, Object>> list) {
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }

        MpObjectServiceImpl.OBJECT_ID_CACHE = new ConcurrentHashMap<>(16);
        // 预加载所有 constructionMappings 数据到内存（减少数据库查询）
        Map<String, Set<String>> typeMappingCache = constructionMappingService.list()
                .stream()
                .collect(Collectors.groupingBy(
                        ConstructionMapping::getConstructionType,
                        Collectors.mapping(ConstructionMapping::getType, Collectors.toSet())
                ));

        List<RelationDetailVo> data = new ArrayList<>();

        // 指定使用自定义线程池
        List<CompletableFuture<Void>> futures = list.stream()
                .map(map -> CompletableFuture.runAsync(() -> {
                    BasicRelation basicRelation = JSON.parseObject(JSON.toJSONString(map), BasicRelation.class);
                    try {
                        if (ObjectUtils.isNotEmpty(map.get(Constant.TYPE))) {
                            String relCode = String.valueOf(map.get(Constant.TYPE));
                            String[] splitRelCode = relCode.split("2");

                            if (splitRelCode.length == 2) {
                                Set<String> oneSet = typeMappingCache.getOrDefault(splitRelCode[0], newHashSet(splitRelCode[0]));
                                Set<String> twoSet = typeMappingCache.getOrDefault(splitRelCode[1], newHashSet(splitRelCode[1]));
                                String newRelCode = generateCartesianProduct(oneSet, twoSet);
                                relCode = newRelCode.isEmpty() ? "" : newRelCode.substring(0, newRelCode.length() - 1);
                            }
                            basicRelation.setRelCode(relCode);
                        }
                        data.add(getRelationDetailVo(basicRelation));
                    } catch (Exception e) {
                        log.error("处理数据异常, map={}", map, e);
                    }
                }, executor)).collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();


// 最终结果转换
      /*  for (Map<String, Object> map : list) {
            BasicRelation basicRelation = JSON.parseObject(JSON.toJSONString(map), BasicRelation.class);
            if (ObjectUtils.isNotEmpty(map.get(Constant.TYPE))) {
                String relCode = String.valueOf(map.get(Constant.TYPE));
                String[] splitRelCode = relCode.split("2");
                Set<String> oneSet = new HashSet<>();
                Set<String> twoSet = new HashSet<>();
                if (splitRelCode.length == 2) {
                    buildTypeSet(splitRelCode[0], oneSet);
                    buildTypeSet(splitRelCode[1], twoSet);
                    Iterator<String> oneIterator = oneSet.iterator();
                    Iterator<String> twoIterator = twoSet.iterator();
                    String newRelCode = "";
                    while (oneIterator.hasNext()) {
                        String one = oneIterator.next();
                        while (twoIterator.hasNext()) {
                            String two = twoIterator.next();
                            newRelCode += one + "2" + two + ",";
                        }
                    }
                    relCode = newRelCode.substring(0, newRelCode.length() - 1);
                }
                basicRelation.setRelCode(relCode);
            }
            data.add(getRelationDetailVo(basicRelation));
        }*/
        return data;
    }

    private Set<String> newHashSet(String element) {
        Set<String> set = new HashSet<>();
        set.add(element);
        return set;
    }

    private String generateCartesianProduct(Set<String> setA, Set<String> setB) {
        return setA.stream()
                .flatMap(a -> setB.stream().map(b -> a + "2" + b))
                .collect(Collectors.joining(","));
    }

    /**
     * 构建getRelationDetailVo
     *
     * @param basicRelation
     * @return
     */
    private RelationDetailVo getRelationDetailVo(BasicRelation basicRelation) {
        final String objFrom = basicRelation.getObjFrom();
        final String objTo = basicRelation.getObjTo();
        String fromName = null, toName = null;
        final RelationModelEnum relationModelEnum = RelationModelEnum.getRelationByRelCode(basicRelation.getRelCode());
        String fromType = null;
        String toType = null;
        if (ObjectUtils.isNotEmpty(relationModelEnum)) {
            fromType = relationModelEnum.getObjFromType();
            toType = relationModelEnum.getObjToType();
            basicRelation.setRelCode(relationModelEnum.getRelName());
        }
        MpObjectServiceImpl mpObjectServiceImpl = mpObjectService.get();

        ObjectDto objFromDto = mpObjectServiceImpl.buildObjectDto(objFrom, true);
        if (ObjectUtils.isNotEmpty(objFromDto)) {
            fromName = objFromDto.getLocalName();
            fromType = objFromDto.getObjType();
        }
        ObjectDto objToDto = mpObjectServiceImpl.buildObjectDto(objTo, true);
        if (ObjectUtils.isNotEmpty(objToDto)) {
            toName = objToDto.getLocalName();
            toType = objToDto.getObjType();
        }
        RelationDetailVo relationDetailVo = RelationDetailVo
                .basicRelation2RelationDetail(basicRelation, fromName, fromType, toName, toType);
        return relationDetailVo;
    }

    /**
     * 根据对象id获取系统
     *
     * @param objectId
     * @return
     */
    public List<SystemDto> getSystemDtoByObjectId(String projectId, String objectId) {
        return basicRelationMapper.getSystemDtoByObjectId(projectId, objectId);
    }

    /**
     * 构建ClassCode和ConstructionTypeSet
     *
     * @param relCode
     * @param classCode
     * @param constructionTypeSet
     * @return
     */
    public String buildClassCodeAndConstructionTypeSet(String relCode, String classCode, Set<String> constructionTypeSet) {
        final List<ConstructionMapping> constructionMappings = constructionMappingService.list(new LambdaQueryWrapper<ConstructionMapping>()
                .select(ConstructionMapping::getConstructionClassCode, ConstructionMapping::getConstructionType)
                .eq(ConstructionMapping::getType, relCode));
        if (!CollectionUtils.isEmpty(constructionMappings)) {
            final List<String> constructionTypes = constructionMappings.stream().distinct().map(ConstructionMapping::getConstructionType).collect(Collectors.toList());
            for (String constructionType : constructionTypes) {
                constructionTypeSet.add(constructionType);
            }
            final List<String> constructionClassCodes = constructionMappings.stream().distinct().map(ConstructionMapping::getConstructionClassCode).collect(Collectors.toList());
            for (String constructionCode : constructionClassCodes) {
                classCode += constructionCode + ",";
            }
        } else {
            constructionTypeSet.add(relCode);
        }
        return classCode;
    }

    /**
     * 构建TypeSet
     *
     * @param relCode
     * @param constructionTypeSet
     * @return
     */
    private void buildTypeSet(String relCode, Set<String> constructionTypeSet) {
        final List<ConstructionMapping> constructionMappings = constructionMappingService.list(new LambdaQueryWrapper<ConstructionMapping>()
                .select(ConstructionMapping::getType).eq(ConstructionMapping::getConstructionType, relCode));
        if (!CollectionUtils.isEmpty(constructionMappings)) {
            final List<String> types = constructionMappings.stream().distinct().map(ConstructionMapping::getType).collect(Collectors.toList());
            for (String type : types) {
                constructionTypeSet.add(type);
            }
        } else {
            constructionTypeSet.add(relCode);
        }
    }

    /**
     * 判断是否重复
     * 1.新增：仅根据主对象或者从对对象是否重复
     * 2.编辑：先根据id查数据库看新、老数据是否相同，排除未修改点报错的情况。
     * 如果新老数据相同则不做任何判断，反之根据relCode判断主对象或从对象。
     *
     * @param entity
     */
    public JsonResult checkObjFromAndObjTo(BasicRelation entity) {
        //如果id为空，则为新建，直接判断是否重复即可
        if (StringUtils.isEmpty(entity.getId())) {
            if (listObject.contains(entity.getRelCode())) {
                return checkObjFrom(entity);
            } else if (listTo.contains(entity.getRelCode())) {
                return checkObjTo(entity);
            }
        } else {
            //如果id不为空，则为编辑，需要先判断关系类型是否被编辑，是则报错不进行编辑，如果为否则需要判断是否重复
            BasicRelation basicRelation = get(entity.getId());
            if (ObjectUtils.isEmpty(basicRelation)) {
                return JsonResult.Fail("关系数据为空");
            }
            boolean objRelCodeFlag = basicRelation.getRelCode().equals(entity.getRelCode());
            if (!objRelCodeFlag) {
                return JsonResult.Fail("关系类型比对异常");
            }
            boolean objFromFlag = basicRelation.getObjFrom().equals(entity.getObjFrom());
            boolean objToFlag = basicRelation.getObjTo().equals(entity.getObjTo());
            if (listObject.contains(entity.getRelCode()) && !objFromFlag) {
                return checkObjFrom(entity);
            } else if (listTo.contains(entity.getRelCode()) && !objToFlag) {
                return checkObjTo(entity);
            }
        }
        return null;
    }

    private JsonResult checkObjFrom(BasicRelation entity) {
        //判断主对象是否重复
        int count = count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
                .eq(BasicRelation::getRelCode, entity.getRelCode()).eq(BasicRelation::getObjFrom, entity.getObjFrom()).eq(BasicRelation::getStatus, 0));
        if (count > 0) {
            return JsonResult.Fail("主对象重复");
        }
        return null;
    }

    private JsonResult checkObjTo(BasicRelation entity) {
        //判断从对象是否重复
        int count = count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
                .eq(BasicRelation::getRelCode, entity.getRelCode()).eq(BasicRelation::getObjTo, entity.getObjTo()).eq(BasicRelation::getStatus, 0));
        if (count > 0) {
            return JsonResult.Fail("从对象重复");
        }
        return null;
    }
}
