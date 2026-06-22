package com.bai04.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private List<CartItemRequest> items;
}