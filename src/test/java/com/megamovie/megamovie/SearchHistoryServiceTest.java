package com.megamovie.megamovie;

import com.megamovie.megamovie.model.SearchHistory;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.model.repository.SearchHistoryRepository;
import com.megamovie.megamovie.service.SearchHistoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SearchHistoryServiceTest {

    @Mock
    private SearchHistoryRepository repository;

    @InjectMocks
    private SearchHistoryService service;

    @Test
    void shouldSaveSearchHistory() {

        service.saveSearchAsync("Avatar", ApiType.OMDB);

        ArgumentCaptor<SearchHistory> captor =
                ArgumentCaptor.forClass(SearchHistory.class);

        verify(repository).save(captor.capture());

        SearchHistory history = captor.getValue();

        assertEquals("Avatar", history.getTitle());
        assertEquals(ApiType.OMDB, history.getApi());
    }

    @Test
    void shouldCallRepositoryOnlyOnce() {

        service.saveSearchAsync("Matrix", ApiType.OMDB);

        verify(repository, times(1))
                .save(any(SearchHistory.class));

        verifyNoMoreInteractions(repository);
    }

}