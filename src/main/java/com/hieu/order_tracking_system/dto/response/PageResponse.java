package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PageResponse<T> {
    private List<T> items;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private boolean hasNext;
}
