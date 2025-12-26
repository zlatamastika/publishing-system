package com.publishing.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class JsonRepository<T> implements Repository<T> {
    private final String filePath;
    private final Class<T> entityClass;
    private final ObjectMapper objectMapper;
    private final Map<Long, T> cache = new ConcurrentHashMap<>();
    private long nextId = 1;

    public JsonRepository(String filePath, Class<T> entityClass) {
        this.filePath = filePath;
        this.entityClass = entityClass;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(
                com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                false
        );
        loadData();
    }

    private synchronized void loadData() {
        try {
            File file = new File(filePath);
            if (file.exists() && file.length() > 0) {
                List<T> entities = objectMapper.readValue(
                        file,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, entityClass)
                );
                cache.clear();
                long maxId = 0;
                for (T entity : entities) {
                    if (entity == null) continue;
                    Long id = getIdFromField(entity);
                    if (id != null) {
                        if (id > maxId) maxId = id;
                        cache.put(id, entity);
                    } else {
                        System.err.println("ВНИМАНИЕ: объект без ID в " + filePath + ": " + entity);
                    }
                }
                nextId = maxId + 1;
            }
        } catch (Exception e) {
            System.err.println("Ошибка загрузки данных из " + filePath + ": " + e.getMessage());
            e.printStackTrace();
            cache.clear();
        }
    }

    private synchronized void saveData() {
        try {
            new File(filePath).getParentFile().mkdirs();
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filePath), new ArrayList<>(cache.values()));
        } catch (IOException e) {
            System.err.println("Ошибка сохранения данных в " + filePath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Универсальный метод получения ID из поля, оканчивающегося на "Id"
    private Long getIdFromField(T entity) {
        try {
            for (Field field : entity.getClass().getDeclaredFields()) {
                if (field.getName().endsWith("Id")) {
                    field.setAccessible(true);
                    Object value = field.get(entity);
                    if (value instanceof Number) {
                        return ((Number) value).longValue();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Универсальный метод установки ID
    private void setIdToField(T entity, Long id) {
        try {
            for (Field field : entity.getClass().getDeclaredFields()) {
                if (field.getName().endsWith("Id")) {
                    field.setAccessible(true);
                    field.set(entity, id);
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public T save(T entity) {
        Long id = getIdFromField(entity);
        if (id == null) {
            id = nextId++;
            setIdToField(entity, id);
        }
        cache.put(id, entity);
        saveData();
        return entity;
    }

    @Override
    public void update(T entity) {
        Long id = getIdFromField(entity);
        if (id != null && cache.containsKey(id)) {
            cache.put(id, entity);
            saveData();
        }
    }

    @Override
    public void delete(Long id) {
        cache.remove(id);
        saveData();
        nextId = cache.isEmpty() ? 1 : cache.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1;
    }

    @Override
    public List<T> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        String lowerQuery = query.toLowerCase();
        return cache.values().stream()
                .filter(e -> e.toString().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    @Override
    public Long getNextId() {
        return nextId;
    }
}