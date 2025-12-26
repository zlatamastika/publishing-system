package com.publishing.repository;

import com.publishing.model.Editor;

public class EditorRepository extends JsonRepository<Editor> {

    public EditorRepository(String filePath) {
        super(filePath, Editor.class);
    }
}