package ua.iasa.searchsystem.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SearchResponseDto(String message, Integer amount, List<SearchResultDto> results) {}
