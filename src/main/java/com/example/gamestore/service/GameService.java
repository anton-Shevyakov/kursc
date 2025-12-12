package com.example.gamestore.service;

import com.example.gamestore.dto.GameRequest;
import com.example.gamestore.dto.GameResponse;
import com.example.gamestore.dto.GameUpdateRequest;
import com.example.gamestore.model.Game;
import com.example.gamestore.repository.GameRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Transactional(readOnly = true)
    public List<GameResponse> listGames(int skip, int limit) {
        int page = skip / Math.max(limit, 1);
        PageRequest pageable = PageRequest.of(page, limit, Sort.by("id"));
        return gameRepository.findAll(pageable)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GameResponse getGame(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game not found"));
        return toResponse(game);
    }

    @Transactional
    public GameResponse createGame(GameRequest request) {
        Game game = new Game();
        game.setTitle(request.title());
        game.setDescription(request.description());
        game.setGenre(request.genre());
        game.setPlatform(request.platform());
        game.setPrice(request.price());
        game.setStock(request.stock());
        game.setReleaseDate(request.releaseDate());
        game.setIsActive(request.isActive());
        Game saved = gameRepository.save(game);
        return toResponse(saved);
    }

    @Transactional
    public GameResponse updateGame(Long id, GameUpdateRequest request) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game not found"));

        if (request.title() != null) game.setTitle(request.title());
        if (request.description() != null) game.setDescription(request.description());
        if (request.genre() != null) game.setGenre(request.genre());
        if (request.platform() != null) game.setPlatform(request.platform());
        if (request.price() != null) game.setPrice(request.price());
        if (request.stock() != null) game.setStock(request.stock());
        if (request.releaseDate() != null) game.setReleaseDate(request.releaseDate());
        if (request.isActive() != null) game.setIsActive(request.isActive());

        Game saved = gameRepository.save(game);
        return toResponse(saved);
    }

    @Transactional
    public void deleteGame(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game not found"));
        gameRepository.delete(game);
    }

    private GameResponse toResponse(Game game) {
        return new GameResponse(
                game.getId(),
                game.getTitle(),
                game.getDescription(),
                game.getGenre(),
                game.getPlatform(),
                game.getPrice(),
                game.getStock(),
                game.getReleaseDate(),
                game.getIsActive()
        );
    }
}

