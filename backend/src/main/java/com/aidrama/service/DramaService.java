package com.aidrama.service;

import com.aidrama.common.Constants;
import com.aidrama.common.PageView;
import com.aidrama.dto.DramaDtos.AuditLogView;
import com.aidrama.dto.DramaDtos.AuditRequest;
import com.aidrama.dto.DramaDtos.DramaDetailView;
import com.aidrama.dto.DramaDtos.DramaRequest;
import com.aidrama.dto.DramaDtos.DramaView;
import com.aidrama.dto.EpisodeDtos.EpisodeView;
import com.aidrama.entity.AuditAction;
import com.aidrama.entity.AuditLog;
import com.aidrama.entity.Drama;
import com.aidrama.entity.DramaStatus;
import com.aidrama.entity.Favorite;
import com.aidrama.entity.User;
import com.aidrama.exception.ApiException;
import com.aidrama.repository.AuditLogRepository;
import com.aidrama.repository.DramaRepository;
import com.aidrama.repository.EpisodeRepository;
import com.aidrama.repository.FavoriteRepository;
import com.aidrama.repository.UserRepository;
import com.aidrama.security.AuthUser;
import com.aidrama.security.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DramaService {

    private final DramaRepository dramaRepository;
    private final EpisodeRepository episodeRepository;
    private final FavoriteRepository favoriteRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final CurrentUser currentUser;

    public DramaService(DramaRepository dramaRepository, EpisodeRepository episodeRepository,
                        FavoriteRepository favoriteRepository, AuditLogRepository auditLogRepository,
                        UserRepository userRepository, CurrentUser currentUser) {
        this.dramaRepository = dramaRepository;
        this.episodeRepository = episodeRepository;
        this.favoriteRepository = favoriteRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.currentUser = currentUser;
    }

    // ---------- 查询 ----------

    public PageView<DramaView> publicPage(String keyword, String category, String sort, int page, int size) {
        Specification<Drama> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), DramaStatus.APPROVED));
            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + keyword.trim().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(category)) {
                predicates.add(cb.equal(root.get("category"), category.trim()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return toPageView(dramaRepository.findAll(spec, pageRequest(page, size, sortOrder(sort))));
    }

    public PageView<DramaView> myPage(String status, String keyword, int page, int size) {
        AuthUser user = currentUser.require();
        DramaStatus statusFilter = parseStatus(status);
        Specification<Drama> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("authorId"), user.id()));
            if (statusFilter != null) {
                predicates.add(cb.equal(root.get("status"), statusFilter));
            }
            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + keyword.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return toPageView(dramaRepository.findAll(spec, pageRequest(page, size, sortOrder("new"))));
    }

    public PageView<DramaView> adminPage(String status, String keyword, int page, int size) {
        DramaStatus statusFilter = parseStatus(status);
        Specification<Drama> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (statusFilter != null) {
                predicates.add(cb.equal(root.get("status"), statusFilter));
            }
            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + keyword.trim().toLowerCase() + "%"));
            }
            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
        return toPageView(dramaRepository.findAll(spec, pageRequest(page, size, sortOrder("new"))));
    }

    public DramaDetailView detail(Long id) {
        Drama drama = getVisible(id);
        List<EpisodeView> episodes = episodeRepository.findByDramaIdOrderByEpisodeNoAsc(id)
                .stream().map(EpisodeView::from).toList();
        DramaView view = toView(drama, authorName(drama.getAuthorId()), isFavorited(drama.getId()));
        return new DramaDetailView(view, episodes);
    }

    // ---------- 写操作 ----------

    @Transactional
    public DramaView create(DramaRequest request) {
        AuthUser user = currentUser.require();
        validateCategory(request.category());
        Drama drama = new Drama();
        applyRequest(drama, request);
        drama.setAuthorId(user.id());
        drama.setStatus(DramaStatus.PENDING);
        drama.setTotalEpisodes(0);
        drama.setPlayCount(0L);
        drama.setRejectReason(null);
        dramaRepository.save(drama);
        writeAudit(drama.getId(), AuditAction.SUBMIT, user.id(), "提交投稿");
        return toView(drama, authorName(user.id()), false);
    }

    @Transactional
    public DramaView update(Long id, DramaRequest request) {
        AuthUser user = currentUser.require();
        Drama drama = getDrama(id);
        checkOwnerOrAdmin(drama, user);
        validateCategory(request.category());
        applyRequest(drama, request);
        if (!user.role().name().equals("ADMIN")) {
            if (drama.getStatus() == DramaStatus.APPROVED
                    || drama.getStatus() == DramaStatus.REJECTED
                    || drama.getStatus() == DramaStatus.OFFLINE) {
                drama.setStatus(DramaStatus.PENDING);
                drama.setRejectReason(null);
                writeAudit(drama.getId(), AuditAction.RESUBMIT, user.id(), "修改后重新提交审核");
            }
        }
        dramaRepository.save(drama);
        return toView(drama, authorName(drama.getAuthorId()), isFavorited(drama.getId()));
    }

    @Transactional
    public void delete(Long id) {
        AuthUser user = currentUser.require();
        Drama drama = getDrama(id);
        checkOwnerOrAdmin(drama, user);
        episodeRepository.deleteByDramaId(id);
        favoriteRepository.deleteByDramaId(id);
        auditLogRepository.deleteByDramaId(id);
        dramaRepository.delete(drama);
    }

    @Transactional
    public DramaView audit(Long id, boolean approve, AuditRequest request) {
        AuthUser admin = currentUser.require();
        if (admin.role() != com.aidrama.entity.Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "仅管理员可以审核");
        }
        Drama drama = getDrama(id);
        if (drama.getStatus() != DramaStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "只能审核待审核状态的作品");
        }
        if (approve) {
            drama.setStatus(DramaStatus.APPROVED);
            drama.setRejectReason(null);
            writeAudit(id, AuditAction.APPROVE, admin.id(),
                    request != null && StringUtils.hasText(request.remark()) ? request.remark().trim() : "审核通过");
        } else {
            String reason = request != null && StringUtils.hasText(request.reason()) ? request.reason().trim() : "未通过审核";
            drama.setStatus(DramaStatus.REJECTED);
            drama.setRejectReason(reason);
            writeAudit(id, AuditAction.REJECT, admin.id(), reason);
        }
        dramaRepository.save(drama);
        return toView(drama, authorName(drama.getAuthorId()), false);
    }

    @Transactional
    public DramaView offline(Long id) {
        AuthUser user = currentUser.require();
        Drama drama = getDrama(id);
        checkOwnerOrAdmin(drama, user);
        if (drama.getStatus() != DramaStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "只有已上架的作品可以下架");
        }
        drama.setStatus(DramaStatus.OFFLINE);
        dramaRepository.save(drama);
        writeAudit(id, AuditAction.OFFLINE, user.id(), "作者下架作品");
        return toView(drama, authorName(drama.getAuthorId()), false);
    }

    @Transactional
    public DramaView resubmit(Long id) {
        AuthUser user = currentUser.require();
        Drama drama = getDrama(id);
        checkOwnerOrAdmin(drama, user);
        if (drama.getStatus() != DramaStatus.REJECTED && drama.getStatus() != DramaStatus.OFFLINE) {
            throw new ApiException(HttpStatus.CONFLICT, "只有已驳回或已下架的作品可以重新提交");
        }
        drama.setStatus(DramaStatus.PENDING);
        drama.setRejectReason(null);
        dramaRepository.save(drama);
        writeAudit(id, AuditAction.RESUBMIT, user.id(), "重新提交审核");
        return toView(drama, authorName(drama.getAuthorId()), false);
    }

    @Transactional
    public DramaView play(Long id) {
        Drama drama = getDrama(id);
        if (drama.getStatus() != DramaStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "作品未上架，暂不可播放");
        }
        drama.setPlayCount(drama.getPlayCount() + 1);
        dramaRepository.save(drama);
        return toView(drama, authorName(drama.getAuthorId()), false);
    }

    @Transactional
    public boolean toggleFavorite(Long id, boolean favorite) {
        AuthUser user = currentUser.require();
        Drama drama = getDrama(id);
        if (drama.getStatus() != DramaStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "作品未上架，暂不可收藏");
        }
        if (favorite) {
            if (!favoriteRepository.existsByUserIdAndDramaId(user.id(), id)) {
                Favorite entity = new Favorite();
                entity.setUserId(user.id());
                entity.setDramaId(id);
                favoriteRepository.save(entity);
            }
            return true;
        }
        favoriteRepository.deleteByUserIdAndDramaId(user.id(), id);
        return false;
    }

    public PageView<DramaView> favoritePage(int page, int size) {
        AuthUser user = currentUser.require();
        List<Favorite> favorites = favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.id());
        int safeSize = Math.min(Math.max(size, 1), 50);
        int current = Math.max(page, 0);
        int from = current * safeSize;
        List<Favorite> slice = from >= favorites.size()
                ? List.of()
                : favorites.subList(from, Math.min(from + safeSize, favorites.size()));
        Map<Long, Drama> dramas = dramaRepository.findAllById(
                        slice.stream().map(Favorite::getDramaId).toList())
                .stream().collect(Collectors.toMap(Drama::getId, Function.identity()));
        List<DramaView> content = slice.stream()
                .map(f -> dramas.get(f.getDramaId()))
                .filter(java.util.Objects::nonNull)
                .map(d -> toView(d, authorName(d.getAuthorId()), true))
                .toList();
        int totalPages = (int) Math.ceil(favorites.size() / (double) safeSize);
        return new PageView<>(content, favorites.size(), current, safeSize, totalPages);
    }

    public List<AuditLogView> auditLogs(Long dramaId) {
        AuthUser user = currentUser.require();
        Drama drama = getDrama(dramaId);
        checkOwnerOrAdmin(drama, user);
        List<AuditLog> logs = auditLogRepository.findByDramaIdOrderByCreatedAtDesc(dramaId);
        Map<Long, User> users = userRepository.findAllById(
                        logs.stream().map(AuditLog::getOperatorId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, Function.identity()));
        return logs.stream().map(log -> {
            User operator = users.get(log.getOperatorId());
            String name = operator == null ? "未知" :
                    (StringUtils.hasText(operator.getNickname()) ? operator.getNickname() : operator.getUsername());
            return new AuditLogView(log.getId(), log.getDramaId(), log.getAction().name(),
                    log.getOperatorId(), name, log.getRemark(), log.getCreatedAt());
        }).toList();
    }

    // ---------- 内部工具 ----------

    private Drama getDrama(Long id) {
        return dramaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "漫剧不存在或已被删除"));
    }

    private Drama getVisible(Long id) {
        Drama drama = getDrama(id);
        var user = currentUser.get();
        boolean visible = drama.getStatus() == DramaStatus.APPROVED
                || (user.isPresent() && user.get().id().equals(drama.getAuthorId()))
                || currentUser.isAdmin();
        if (!visible) {
            throw new ApiException(HttpStatus.NOT_FOUND, "漫剧不存在或已被删除");
        }
        return drama;
    }

    private void checkOwnerOrAdmin(Drama drama, AuthUser user) {
        if (!drama.getAuthorId().equals(user.id()) && user.role() != com.aidrama.entity.Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能操作自己的作品");
        }
    }

    private void validateCategory(String category) {
        if (!Constants.CATEGORIES.contains(category)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "分类不合法");
        }
    }

    private void applyRequest(Drama drama, DramaRequest request) {
        drama.setTitle(request.title().trim());
        drama.setCategory(request.category().trim());
        drama.setCoverUrl(StringUtils.hasText(request.coverUrl()) ? request.coverUrl().trim() : null);
        drama.setDescription(StringUtils.hasText(request.description()) ? request.description().trim() : null);
        drama.setRating(request.rating());
        drama.setReleaseDate(request.releaseDate());
    }

    private PageRequest pageRequest(int page, int size, Sort sort) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        return PageRequest.of(Math.max(page, 0), safeSize, sort);
    }

    private Sort sortOrder(String sort) {
        return switch (sort == null ? "hot" : sort) {
            case "new" -> Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
            case "rating" -> Sort.by(Sort.Order.desc("rating").nullsLast(), Sort.Order.desc("playCount"));
            default -> Sort.by(Sort.Order.desc("playCount"), Sort.Order.desc("id"));
        };
    }

    private DramaStatus parseStatus(String status) {
        if (!StringUtils.hasText(status) || "ALL".equalsIgnoreCase(status)) {
            return null;
        }
        try {
            return DramaStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "状态参数不合法");
        }
    }

    private PageView<DramaView> toPageView(Page<Drama> page) {
        List<Drama> dramas = page.getContent();
        Map<Long, String> authors = authorNames(dramas.stream().map(Drama::getAuthorId).collect(Collectors.toSet()));
        Set<Long> favorited = favoriteDramaIds();
        List<DramaView> content = dramas.stream()
                .map(d -> toView(d, authors.getOrDefault(d.getAuthorId(), "未知作者"), favorited.contains(d.getId())))
                .toList();
        return PageView.of(page, content);
    }

    private Map<Long, String> authorNames(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        Map<Long, String> result = new HashMap<>();
        for (User user : userRepository.findAllById(ids)) {
            result.put(user.getId(), StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername());
        }
        return result;
    }

    private String authorName(Long id) {
        return userRepository.findById(id)
                .map(user -> StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername())
                .orElse("未知作者");
    }

    private Set<Long> favoriteDramaIds() {
        return currentUser.get()
                .map(user -> favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.id()).stream()
                        .map(Favorite::getDramaId).collect(Collectors.toSet()))
                .orElseGet(HashSet::new);
    }

    private boolean isFavorited(Long dramaId) {
        return currentUser.get()
                .map(user -> favoriteRepository.existsByUserIdAndDramaId(user.id(), dramaId))
                .orElse(false);
    }

    private void writeAudit(Long dramaId, AuditAction action, Long operatorId, String remark) {
        AuditLog log = new AuditLog();
        log.setDramaId(dramaId);
        log.setAction(action);
        log.setOperatorId(operatorId);
        log.setRemark(remark);
        auditLogRepository.save(log);
    }

    private DramaView toView(Drama drama, String authorName, boolean favorited) {
        return new DramaView(drama.getId(), drama.getTitle(), drama.getCoverUrl(), drama.getCategory(),
                drama.getDescription(), drama.getTotalEpisodes(), drama.getStatus().name(),
                drama.getPlayCount(), drama.getRating(), drama.getReleaseDate(), drama.getRejectReason(),
                drama.getAuthorId(), authorName, favorited, drama.getCreatedAt(), drama.getUpdatedAt());
    }
}
