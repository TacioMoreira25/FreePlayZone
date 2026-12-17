package com.freeplayzone.FreePlayZone.domain.gameLibrary;

import com.freeplayzone.FreePlayZone.domain.user.User;
import com.freeplayzone.FreePlayZone.dto.GamesResponseDTO;
import com.freeplayzone.FreePlayZone.repository.GameLibraryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameLibraryServiceTest {

    @Mock
    private GameLibraryRepository gameLibraryRepository;

    @InjectMocks
    private GameLibraryService gameLibraryService;

    @Test
    void addJogo_ShouldSave_WhenNotInLibrary() {
        User user = new User(1L, "Tácio", "tacio@email.com", "pwd");
        GamesResponseDTO dto = new GamesResponseDTO("Warframe", "img.png", "Action", "2013", true);
        when(gameLibraryRepository.findByUserAndName(user, "Warframe")).thenReturn(Optional.empty());

        gameLibraryService.addJogo(user, dto);

        verify(gameLibraryRepository).save(any(GameLibrary.class));
    }

    @Test
    void addJogo_ShouldThrow_WhenAlreadyInLibrary() {
        User user = new User(1L, "Tácio", "tacio@email.com", "pwd");
        GamesResponseDTO dto = new GamesResponseDTO("Warframe", "img.png", "Action", "2013", true);
        when(gameLibraryRepository.findByUserAndName(user, "Warframe")).thenReturn(Optional.of(new GameLibrary()));

        assertThrows(RuntimeException.class, () -> gameLibraryService.addJogo(user, dto));
        verify(gameLibraryRepository, never()).save(any());
    }

    @Test
    void listarBiblioteca_ShouldMapEntitiesToDtos() {
        User user = new User(1L, "Tácio", "tacio@email.com", "pwd");
        GameLibrary game = new GameLibrary();
        game.setName("Path of Exile");
        game.setImageUrl("poe.png");
        game.setMainGenre("RPG");
        game.setReleaseDate("2013");
        game.setFree(true);

        when(gameLibraryRepository.findAllByUser(user)).thenReturn(List.of(game));

        List<GamesResponseDTO> result = gameLibraryService.listarBiblioteca(user);

        assertEquals(1, result.size());
        assertEquals("Path of Exile", result.get(0).name());
        assertTrue(result.get(0).isFree());
    }

    @Test
    void removerJogo_ShouldDelegateToRepository() {
        User user = new User(1L, "Tácio", "tacio@email.com", "pwd");

        gameLibraryService.removerJogo(user, "Warframe");

        verify(gameLibraryRepository).deleteByUserAndName(user, "Warframe");
    }
}
