package com.whut.lostfoundsys.service.impl;

import com.whut.lostfoundsys.common.constant.ArticleState;
import com.whut.lostfoundsys.common.exception.AppException;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.mapper.ArticleMapper;
import com.whut.lostfoundsys.model.dto.ArticlePostDTO;
import com.whut.lostfoundsys.model.dto.ArticleQuery;
import com.whut.lostfoundsys.model.entity.LostArticle;
import com.whut.lostfoundsys.security.UserContext;
import com.whut.lostfoundsys.service.ArticleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 物品业务实现 — 核心业务逻辑
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    private static final Logger log = LoggerFactory.getLogger(ArticleServiceImpl.class);
    /** 物品默认过期天数 */
    private static final int DEFAULT_EXPIRE_DAYS = 30;

    private final ArticleMapper articleMapper;

    public ArticleServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    @Override
    public LostArticle publish(Long userId, ArticlePostDTO dto) {
        // ---- 重复发布校验 ----
        int duplicate = articleMapper.countRecentDuplicate(userId, dto.getArticleType(), dto.getTitle());
        if (duplicate > 0) {
            throw new AppException("您在24小时内已发布过相同标题的物品，请勿重复发布");
        }

        LostArticle article = buildArticleFromDTO(dto);
        article.setPublisherId(userId);
        article.setArticleState(ArticleState.PENDING.name());
        // 设置30天后过期
        article.setExpiryTime(LocalDateTime.now().plusDays(DEFAULT_EXPIRE_DAYS));

        articleMapper.insert(article);
        log.info("物品发布成功: id={}, type={}, title={}", article.getId(), dto.getArticleType(), dto.getTitle());
        return article;
    }

    @Override
    public LostArticle getDetail(Long id) {
        LostArticle article = articleMapper.selectById(id);
        if (article == null) {
            throw new AppException("物品信息不存在或已被删除");
        }
        return article;
    }

    @Override
    public PageView<LostArticle> listPublic(ArticleQuery query) {
        // 公开列表只显示待认领状态的物品
        int offset = query.getOffset();
        List<LostArticle> articles = articleMapper.selectArticleList(
                query.getType(), "PENDING",
                query.getCategoryId(), query.getKeyword(), query.getLocation(),
                offset, query.getSize());
        long total = articleMapper.countArticleList(
                query.getType(), "PENDING",
                query.getCategoryId(), query.getKeyword(), query.getLocation());
        return PageView.of(articles, total, query.getPage(), query.getSize());
    }

    @Override
    public PageView<LostArticle> listMyArticles(Long userId, String type, int page, int size) {
        int offset = (page - 1) * size;
        List<LostArticle> articles = articleMapper.selectMyArticles(userId, type, offset, size);
        long total = articleMapper.countMyArticles(userId, type);
        return PageView.of(articles, total, page, size);
    }

    @Override
    public LostArticle update(Long id, Long userId, ArticlePostDTO dto) {
        LostArticle existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new AppException("物品不存在");
        }
        // 权限校验：只有发布者或管理员可以编辑
        if (!existing.getPublisherId().equals(userId) && !UserContext.isAdministrator()) {
            throw new AppException(403, "无权编辑他人发布的物品");
        }
        // 只能修改待认领状态的物品
        if (!ArticleState.PENDING.name().equals(existing.getArticleState())) {
            throw new AppException("物品已被认领或已过期，无法修改");
        }

        LostArticle article = buildArticleFromDTO(dto);
        article.setId(id);
        articleMapper.update(article);
        log.info("物品更新成功: id={}", id);
        return existing;
    }

    @Override
    public void delete(Long id, Long userId) {
        LostArticle existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new AppException("物品不存在");
        }
        // 权限校验
        if (!existing.getPublisherId().equals(userId) && !UserContext.isAdministrator()) {
            throw new AppException(403, "无权删除他人发布的物品");
        }
        articleMapper.deleteById(id);
        log.info("物品删除成功: id={}", id);
    }

    @Override
    public PageView<LostArticle> adminList(ArticleQuery query) {
        int offset = query.getOffset();
        List<LostArticle> articles = articleMapper.selectArticleList(
                query.getType(), query.getStatus(),
                query.getCategoryId(), query.getKeyword(), query.getLocation(),
                offset, query.getSize());
        long total = articleMapper.countArticleList(
                query.getType(), query.getStatus(),
                query.getCategoryId(), query.getKeyword(), query.getLocation());
        return PageView.of(articles, total, query.getPage(), query.getSize());
    }

    @Override
    public void adminExpire(Long id) {
        LostArticle existing = articleMapper.selectById(id);
        if (existing == null) {
            throw new AppException("物品不存在");
        }
        if (!ArticleState.PENDING.name().equals(existing.getArticleState())) {
            throw new AppException("当前物品状态不允许此操作");
        }
        articleMapper.updateState(id, ArticleState.EXPIRED.name(), null);
        log.info("管理员手动下架物品: id={}", id);
    }

    /**
     * DTO转Entity
     */
    private LostArticle buildArticleFromDTO(ArticlePostDTO dto) {
        LostArticle article = new LostArticle();
        article.setArticleType(dto.getArticleType());
        article.setTitle(dto.getTitle());
        article.setDescription(dto.getDescription());
        article.setCategoryId(dto.getCategoryId());
        article.setPictureUrls(dto.getPictureUrls());
        article.setLocationInfo(dto.getLocationInfo());
        if (dto.getHappenedAt() != null && !dto.getHappenedAt().isBlank()) {
            article.setHappenedAt(parseDateTime(dto.getHappenedAt()));
        }
        article.setContactPerson(dto.getContactPerson());
        article.setContactTel(dto.getContactTel());
        article.setContactQq(dto.getContactQq());
        article.setContactWx(dto.getContactWx());
        return article;
    }

    /**
     * 灵活解析前端传来的时间字符串
     * 兼容格式: "2026-06-21T16:00:00.000Z" (JS toISOString) / "2026-06-21T16:00:00" / "2026-06-21 16:00:00"
     */
    private LocalDateTime parseDateTime(String timeStr) {
        try {
            // 先尝试 OffsetDateTime（处理带 Z 或 +08:00 的 ISO 格式）
            return OffsetDateTime.parse(timeStr).toLocalDateTime();
        } catch (DateTimeParseException e1) {
            try {
                // 尝试标准 LocalDateTime（不带时区）
                return LocalDateTime.parse(timeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException e2) {
                // 最后尝试常见的中文格式 yyyy-MM-dd HH:mm:ss
                return LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
        }
    }
}
