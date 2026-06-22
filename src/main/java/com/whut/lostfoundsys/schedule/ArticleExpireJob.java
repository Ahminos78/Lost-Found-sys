package com.whut.lostfoundsys.schedule;

import com.whut.lostfoundsys.mapper.ArticleMapper;
import com.whut.lostfoundsys.model.entity.LostArticle;
import com.whut.lostfoundsys.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 物品自动过期定时任务
 *
 * 每20分钟扫描一次数据库，将已超过过期时间的待认领物品
 * 自动标记为 EXPIRED 状态，并向发布者发送系统通知
 */
@Component
public class ArticleExpireJob {

    private static final Logger log = LoggerFactory.getLogger(ArticleExpireJob.class);

    private final ArticleMapper articleMapper;
    private final MessageService messageService;

    public ArticleExpireJob(ArticleMapper articleMapper,
                            MessageService messageService) {
        this.articleMapper = articleMapper;
        this.messageService = messageService;
    }

    /**
     * 定时扫描并且执行批量过期
     * cron: 每20分钟执行一次 (00, 20, 40分时触发)
     */
    @Scheduled(cron = "0 */20 * * * ?")
    public void execute() {
        log.debug("开始扫描过期物品...");
        try {
            // 先查询将要过期的物品（用于发送通知）
            List<LostArticle> expiredArticles = articleMapper.selectExpiredPending();
            if (!expiredArticles.isEmpty()) {
                for (LostArticle article : expiredArticles) {
                    messageService.sendMessage(
                            article.getPublisherId(),
                            "ARTICLE_EXPIRED",
                            "您的物品已自动下架",
                            "您发布的物品「" + article.getTitle()
                            + "」已超过有效期，系统已自动将其标记为\"已过期\"。"
                            + "如有需要，请重新发布。",
                            article.getId()
                    );
                }
            }

            // 执行批量过期更新
            int updated = articleMapper.batchExpire();
            if (updated > 0) {
                log.info("物品过期扫描完成: 本次过期 {} 件物品", updated);
            }
        } catch (Exception e) {
            log.error("物品过期扫描异常", e);
        }
    }
}
