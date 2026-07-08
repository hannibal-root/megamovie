package com.megamovie.megamovie.service;

import com.megamovie.megamovie.model.SearchHistory;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.model.repository.SearchHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchHistoryService {

    private final SearchHistoryRepository repository;

    @Async
    public void saveSearchAsync(String title, ApiType api) {

        try {

            SearchHistory history = SearchHistory.builder()
                    .title(title)
                    .api(api)
                    .build();

            repository.save(history);

            log.debug("Search history saved: title='{}', api={}", title, api);

        } catch (Exception ex) {

            log.warn("Failed to save search history for title='{}', api={}", title, api, ex);

        }
    }
}