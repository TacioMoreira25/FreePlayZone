package com.freeplayzone.FreePlayZone.domain.games;

import com.freeplayzone.FreePlayZone.dto.GamesResponseDTO;
import com.freeplayzone.FreePlayZone.dto.PreferenceRequestDTO;
import com.freeplayzone.FreePlayZone.infra.client.GeminiService;
import com.freeplayzone.FreePlayZone.infra.client.RawgService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameRecommendationServiceTest {

    @Mock
    private GeminiService geminiService;

    @Mock
    private RawgService rawgService;

    @InjectMocks
    private GameRecommendationService service;

    @Test
    void recommendGames_ShouldMergeExplicitAndExtractedGenresWithoutDuplicates() {
        PreferenceRequestDTO req = new PreferenceRequestDTO(List.of("action"), "jogo de ação e rpg");
        when(geminiService.extractGenresFromDescription("jogo de ação e rpg"))
                .thenReturn(List.of("action", "rpg"));
        when(rawgService.searchGamesByGenres(anyList()))
                .thenReturn(List.of(new GamesResponseDTO("Dauntless", "img", "RPG", "2019", true)));

        List<GamesResponseDTO> result = service.recommendGames(req);

        assertEquals(1, result.size());
        verify(rawgService).searchGamesByGenres(argThat(list ->
                list.size() == 2 && list.contains("action") && list.contains("rpg")));
    }

    @Test
    void recommendGames_ShouldNotCallGemini_WhenDescriptionIsBlank() {
        PreferenceRequestDTO req = new PreferenceRequestDTO(List.of("shooter"), "   ");
        when(rawgService.searchGamesByGenres(anyList())).thenReturn(List.of());

        service.recommendGames(req);

        verifyNoInteractions(geminiService);
        verify(rawgService).searchGamesByGenres(List.of("shooter"));
    }
}
