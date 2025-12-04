package com.work.collect.common.model;

import lombok.Data;

import java.util.List;

@Data
public class FormattedTextModel {
    private String text;
    private List<TextEntityModel> entities;
}
