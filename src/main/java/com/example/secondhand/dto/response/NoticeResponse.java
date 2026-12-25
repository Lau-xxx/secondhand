package com.example.secondhand.dto.response;

import com.example.secondhand.entity.Notice;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 公告响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeResponse {
    /**
     * 公告编号
     */
    private Long id;

    /**
     * 公告标题
     */
    private String title;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 是否置顶：0否，1是
     */
    private Integer isTop;

    /**
     * 公告状态：0草稿，1已发布
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 将公告实体转换为公告响应对象
     *
     * @param notice 公告实体
     * @return 公告响应对象
     */
    public static NoticeResponse from(Notice notice) {
        return new NoticeResponse(
                notice.getId(),
                notice.getTitle(),
                notice.getContent(),
                notice.getIsTop(),
                notice.getStatus(),
                notice.getCreateTime(),
                notice.getUpdateTime()
        );
    }
}
