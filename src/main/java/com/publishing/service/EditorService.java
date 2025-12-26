package com.publishing.service;

import com.publishing.model.Editor;
import com.publishing.repository.EditorRepository;

import java.util.List;
import java.util.Optional;

public class EditorService {
    private final EditorRepository editorRepository;

    public EditorService(EditorRepository editorRepository) {
        this.editorRepository = editorRepository;
    }

    public Optional<Editor> findById(Long id) {
        return editorRepository.findById(id);
    }

    public List<Editor> findAll() {
        return editorRepository.findAll();
    }

    public Editor save(Editor editor) {
        return editorRepository.save(editor);
    }

    public void update(Editor editor) {
        editorRepository.update(editor);
    }

    public void delete(Long id) {
        editorRepository.delete(id);
    }

    public List<Editor> search(String query) {
        return editorRepository.search(query);
    }
}