package com.hdwa.constructionJidian.core.vo;

import com.hdwa.constructionJidian.core.entity.Season;
import lombok.Data;

import java.util.List;

/**
 * @author 孙率众
 */
@Data
public class SeasonVo {

    /**
     * 气候带
     */
    private String climate;

    /**
     * 季节数组
     */
    private List<Season> seasons;
}
