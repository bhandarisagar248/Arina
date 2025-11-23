package com.arinax.playloads;

import java.util.List;

import lombok.Data;

@Data
public class WinnerRequest {
    private List<Integer> userIds;
    private Double position;
    private String message;
}
