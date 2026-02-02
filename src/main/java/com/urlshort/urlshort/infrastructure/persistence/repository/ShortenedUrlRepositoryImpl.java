package com.urlshort.urlshort.infrastructure.persistence.repository;

import com.urlshort.urlshort.domain.model.ShortenedUrl;
import com.urlshort.urlshort.domain.repository.ShortenedUrlRepository;
import com.urlshort.urlshort.infrastructure.persistence.entity.ShortenedUrlEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ShortenedUrlRepositoryImpl implements ShortenedUrlRepository {

    private final JpaShortenedUrlRepository jpaShortenedUrlRepository;

    public ShortenedUrlRepositoryImpl(JpaShortenedUrlRepository jpaShortenedUrlRepository) {
        this.jpaShortenedUrlRepository = jpaShortenedUrlRepository;
    }

    @Override
    public ShortenedUrl save(ShortenedUrl shortenedUrl) {
        ShortenedUrlEntity entity;
        if (shortenedUrl.getId() != null) {
            // Update existing entity
            entity = jpaShortenedUrlRepository.findById(shortenedUrl.getId())
                    .orElseThrow(() -> new IllegalStateException("Entity not found for update"));
            entity.updateFromDomainModel(shortenedUrl);
        } else {
            // Create new entity
            entity = ShortenedUrlEntity.fromDomainModel(shortenedUrl);
        }

        ShortenedUrlEntity savedEntity = jpaShortenedUrlRepository.save(entity);
        return savedEntity.toDomainModel();
    }

    @Override
    public Optional<ShortenedUrl> findByShortCode(String shortCode) {
        return jpaShortenedUrlRepository.findByShortCode(shortCode)
                .map(ShortenedUrlEntity::toDomainModel);
    }

    @Override
    public Optional<ShortenedUrl> findByOriginalUrl(String originalUrl) {
        return Optional.empty();
    }

    @Override
    public boolean existsByShortCode(String shortCode) {
        return false;
    }

    @Override
    public List<ShortenedUrl> findAllActive() {
        return List.of();
    }

    @Override
    public void deleteByShortCode(String shortCode) {

    }

    @Override
    public List<ShortenedUrl> findByClickCountGreaterThan(Long minClicks) {
        return List.of();
    }
}
