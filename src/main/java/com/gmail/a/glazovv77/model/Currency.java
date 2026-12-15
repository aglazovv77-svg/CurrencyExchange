package com.gmail.a.glazovv77.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Currency {

    private final Long id;
    private final String code;
    private final String fullName;
    private final String sign;
}
