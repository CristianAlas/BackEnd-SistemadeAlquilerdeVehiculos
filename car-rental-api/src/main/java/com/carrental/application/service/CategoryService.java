package com.carrental.application.service;

import com.carrental.application.dto.response.CategoryResponse;
import com.carrental.application.mapper.CategoryMapper;
import com.carrental.domain.entity.Category;
import com.carrental.domain.repository.CategoryRepository;
import com.carrental.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    // Método para obtener todas las categorías
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        log.debug("Obteniendo todas las categorías");
        List<Category> categories = categoryRepository.findAll();
        return categoryMapper.toResponseList(categories);
    }

    // Método para obtener solo las categorías activas
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        log.debug("Obteniendo categorías activas");
        List<Category> categories = categoryRepository.findByActiveTrue();
        return categoryMapper.toResponseList(categories);
    }

    // Método para obtener una categoría por ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        log.debug("Buscando categoría con ID: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con ID: " + id));
        return categoryMapper.toResponse(category);
    }

    // Método para obtener una categoría por nombre
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryByName(String name) {
        log.debug("Buscando categoría con nombre: {}", name);
        Category category = categoryRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con nombre: " + name));
        return categoryMapper.toResponse(category);
    }

    // Método para crear una nueva categoría
    @Transactional
    public CategoryResponse createCategory(String name, String description, String imageUrl) {
        log.info("Creando nueva categoría: {}", name);

        if (categoryRepository.existsByName(name)) {
            throw new IllegalArgumentException("Ya existe una categoría con el nombre: " + name);
        }

        Category category = Category.builder()
                .name(name)
                .description(description)
                .imageUrl(imageUrl)
                .active(true)
                .build();

        Category savedCategory = categoryRepository.save(category);
        log.info("Categoría creada exitosamente con ID: {}", savedCategory.getId());

        return categoryMapper.toResponse(savedCategory);
    }

    // Método para actualizar una categoría existente
    @Transactional
    public CategoryResponse updateCategory(Long id, String name, String description, String imageUrl) {
        log.info("Actualizando categoría con ID: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con ID: " + id));

        if (!category.getName().equals(name) && categoryRepository.existsByName(name)) {
            throw new IllegalArgumentException("Ya existe una categoría con el nombre: " + name);
        }

        category.setName(name);
        category.setDescription(description);
        category.setImageUrl(imageUrl);

        Category updatedCategory = categoryRepository.save(category);
        log.info("Categoría actualizada exitosamente con ID: {}", updatedCategory.getId());

        return categoryMapper.toResponse(updatedCategory);
    }

    // Método para activar o desactivar una categoría
    @Transactional
    public CategoryResponse toggleCategoryStatus(Long id, boolean active) {
        log.info("Cambiando estado de categoría con ID: {} a {}", id, active);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con ID: " + id));

        category.setActive(active);
        Category updatedCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        log.info("Eliminando categoría con ID: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con ID: " + id));

        if (category.getVehicles() != null && !category.getVehicles().isEmpty()) {
            throw new IllegalStateException(
                    "No se puede eliminar la categoría porque tiene vehículos asociados");
        }

        categoryRepository.delete(category);
        log.info("Categoría eliminada exitosamente con ID: {}", id);
    }

}
