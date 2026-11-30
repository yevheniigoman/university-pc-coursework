package ua.iasa.searchsystem.dto;

import java.util.List;

public record SearchResponseDto(int amount, List<SearchResultDto> results) {}
