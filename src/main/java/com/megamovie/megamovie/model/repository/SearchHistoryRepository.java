package com.megamovie.megamovie.model.repository;

import com.megamovie.megamovie.model.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchHistoryRepository
        extends JpaRepository<SearchHistory, Long> {
}
