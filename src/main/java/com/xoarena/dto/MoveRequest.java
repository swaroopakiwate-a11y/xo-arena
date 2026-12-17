package com.xoarena.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request payload representing a single player move at (row, col).
 */
public class MoveRequest {

    @NotNull(message = "Row coordinate is required")
    private Integer row;

    @NotNull(message = "Column coordinate is required")
    private Integer col;

    public MoveRequest() {
    }

    public MoveRequest(Integer row, Integer col) {
        this.row = row;
        this.col = col;
    }

    public Integer getRow() {
        return row;
    }

    public void setRow(Integer row) {
        this.row = row;
    }

    public Integer getCol() {
        return col;
    }

    public void setCol(Integer col) {
        this.col = col;
    }
}
