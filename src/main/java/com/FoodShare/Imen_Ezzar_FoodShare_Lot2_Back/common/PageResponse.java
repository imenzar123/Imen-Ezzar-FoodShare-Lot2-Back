package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.common;


import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResponse<T> {
    private List<T> content;
    private int number;
    private int size ;
    private long  totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
}
