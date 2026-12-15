package com.aidrama.service;

import com.aidrama.dto.EpisodeDtos.EpisodeRequest;
import com.aidrama.dto.EpisodeDtos.EpisodeView;
import com.aidrama.entity.Drama;
import com.aidrama.entity.DramaStatus;
import com.aidrama.entity.Episode;
import com.aidrama.entity.Role;
import com.aidrama.exception.ApiException;
import com.aidrama.repository.DramaRepository;
import com.aidrama.repository.EpisodeRepository;
import com.aidrama.security.AuthUser;
import com.aidrama.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EpisodeService {

    private final EpisodeRepository episodeRepository;
    private final DramaRepository dramaRepository;
    private final CurrentUser currentUser;

    public EpisodeService(EpisodeRepository episodeRepository, DramaRepository dramaRepository,
                          CurrentUser currentUser) {
        this.episodeRepository = episodeRepository;
        this.dramaRepository = dramaRepository;
        this.currentUser = currentUser;
    }

    public List<EpisodeView> list(Long dramaId) {
        Drama drama = getDrama(dramaId);
        var user = currentUser.get();
        boolean visible = drama.getStatus() == DramaStatus.APPROVED
                || (user.isPresent() && user.get().id().equals(drama.getAuthorId()))
                || currentUser.isAdmin();
        if (!visible) {
            throw new ApiException(HttpStatus.NOT_FOUND, "漫剧不存在或已被删除");
        }
        return episodeRepository.findByDramaIdOrderByEpisodeNoAsc(dramaId)
                .stream().map(EpisodeView::from).toList();
    }

    @Transactional
    public EpisodeView create(Long dramaId, EpisodeRequest request) {
        AuthUser user = currentUser.require();
        Drama drama = getDrama(dramaId);
        checkOwnerOrAdmin(drama, user);
        if (episodeRepository.existsByDramaIdAndEpisodeNo(dramaId, request.episodeNo())) {
            throw new ApiException(HttpStatus.CONFLICT, "该集数已存在，请更换集数");
        }
        Episode episode = new Episode();
        episode.setDramaId(dramaId);
        apply(episode, request);
        episode.setPlayCount(0L);
        episodeRepository.save(episode);
        syncTotalEpisodes(drama);
        return EpisodeView.from(episode);
    }

    @Transactional
    public EpisodeView update(Long id, EpisodeRequest request) {
        AuthUser user = currentUser.require();
        Episode episode = getEpisode(id);
        Drama drama = getDrama(episode.getDramaId());
        checkOwnerOrAdmin(drama, user);
        if (episodeRepository.existsByDramaIdAndEpisodeNoAndIdNot(drama.getId(), request.episodeNo(), id)) {
            throw new ApiException(HttpStatus.CONFLICT, "该集数已存在，请更换集数");
        }
        apply(episode, request);
        episodeRepository.save(episode);
        return EpisodeView.from(episode);
    }

    @Transactional
    public void delete(Long id) {
        AuthUser user = currentUser.require();
        Episode episode = getEpisode(id);
        Drama drama = getDrama(episode.getDramaId());
        checkOwnerOrAdmin(drama, user);
        episodeRepository.delete(episode);
        syncTotalEpisodes(drama);
    }

    @Transactional
    public EpisodeView play(Long id) {
        Episode episode = getEpisode(id);
        Drama drama = getDrama(episode.getDramaId());
        if (drama.getStatus() != DramaStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "作品未上架，暂不可播放");
        }
        episode.setPlayCount(episode.getPlayCount() + 1);
        drama.setPlayCount(drama.getPlayCount() + 1);
        dramaRepository.save(drama);
        episodeRepository.save(episode);
        return EpisodeView.from(episode);
    }

    private void apply(Episode episode, EpisodeRequest request) {
        episode.setEpisodeNo(request.episodeNo());
        episode.setTitle(request.title().trim());
        episode.setDuration(request.duration());
        episode.setVideoUrl(StringUtils.hasText(request.videoUrl()) ? request.videoUrl().trim() : null);
    }

    private void syncTotalEpisodes(Drama drama) {
        long count = episodeRepository.countByDramaId(drama.getId());
        drama.setTotalEpisodes((int) count);
        dramaRepository.save(drama);
    }

    private Drama getDrama(Long id) {
        return dramaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "漫剧不存在或已被删除"));
    }

    private Episode getEpisode(Long id) {
        return episodeRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "剧集不存在或已被删除"));
    }

    private void checkOwnerOrAdmin(Drama drama, AuthUser user) {
        if (!drama.getAuthorId().equals(user.id()) && user.role() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能操作自己的作品");
        }
    }
}
