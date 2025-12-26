package com.publishing.service;

import com.publishing.model.Manuscript;
import com.publishing.model.Review;
import com.publishing.repository.ManuscriptRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ManuscriptService {
    private final ManuscriptRepository manuscriptRepository;

    public ManuscriptService(ManuscriptRepository manuscriptRepository) {
        this.manuscriptRepository = manuscriptRepository;
    }

    public Optional<Manuscript> findById(Long id) {
        return manuscriptRepository.findById(id);
    }

    public List<Manuscript> findAll() {
        return manuscriptRepository.findAll();
    }

    public Manuscript save(Manuscript manuscript) {
        return manuscriptRepository.save(manuscript);
    }

    public void update(Manuscript manuscript) {
        manuscriptRepository.update(manuscript);
    }

    public void delete(Long id) {
        manuscriptRepository.delete(id);
    }

    public List<Manuscript> search(String query) {
        return manuscriptRepository.search(query);
    }

    public void updateManuscriptStatusByReviews(Long manuscriptId, ReviewService reviewService) {
        Manuscript manuscript = findById(manuscriptId).orElse(null);
        if (manuscript == null || !"UNDER_REVIEW".equals(manuscript.getStatus())) {
            return; // Обновляем только рукописи в статусе UNDER_REVIEW
        }

        List<Review> reviews = reviewService.findAll().stream()
                .filter(r -> r.getManuscriptId().equals(manuscriptId))
                .collect(Collectors.toList());

        if (reviews.isEmpty()) {
            return; // Нет рецензий — ничего не делаем
        }

        // Проверяем, все ли рецензии отправлены (не ASSIGNED)
        boolean allCompleted = reviews.stream()
                .noneMatch(r -> "ASSIGNED".equals(r.getRecommendation()));

        if (!allCompleted) {
            return; // Не все рецензии готовы
        }

        // Проверяем рекомендации
        boolean hasReject = reviews.stream().anyMatch(r -> "REJECT".equals(r.getRecommendation()));
        boolean hasAccept = reviews.stream().allMatch(r -> "ACCEPT".equals(r.getRecommendation()));
        boolean hasRevision = reviews.stream().anyMatch(r ->
                "MINOR_REVISION".equals(r.getRecommendation()) ||
                        "MAJOR_REVISION".equals(r.getRecommendation()));

        String newStatus;
        if (hasReject) {
            newStatus = "REJECTED";
        } else if (hasAccept) {
            newStatus = "ACCEPTED";
        } else if (hasRevision) {
            newStatus = "REVISION_REQUESTED";
        } else {
            return; // Неизвестный случай
        }

        manuscript.setStatus(newStatus);
        update(manuscript);
    }
}