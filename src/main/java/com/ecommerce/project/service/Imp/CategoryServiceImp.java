package com.ecommerce.project.service.Imp;

import com.ecommerce.project.customException.APIException;
import com.ecommerce.project.customException.ResourceNotFoundException;
import com.ecommerce.project.DTO.CategoryDTO;
import com.ecommerce.project.DTO.CategoryResponse;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.repository.CategoryRepository;
import com.ecommerce.project.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImp implements CategoryService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public CategoryResponse getAllCategories(int pageNumber,int pageSize,String sortBy,
                                             String sortOrder) {

        Sort sortAndOrder;
        if(sortOrder.equalsIgnoreCase("asc")){

            sortAndOrder = Sort.by(Sort.Order.asc(sortBy));
        }
        else{
            sortAndOrder = Sort.by(Sort.Order.desc(sortBy));
        }
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(pageDetails);
        List<Category> categories = categoryPage.getContent();

        if(categories.isEmpty()){

            throw new APIException("Categories are not found!!!");
        }
        List<CategoryDTO> categorieList =  categories.stream().
                map(category -> modelMapper.map(category,CategoryDTO.class))
               .toList();

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setCategoriesContent(categorieList);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDto) {

        Category category = modelMapper.map(categoryDto,Category.class);
        if((categoryRepository.existsByCategoryName(category.getCategoryName()))){

            throw new APIException(category.getCategoryName() + " category is already exist!!!");
        }
        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory,CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {

       Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));

       categoryRepository.delete(category);
       return modelMapper.map(category,CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO category) {

       Category findCategoryFromDb = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));

       findCategoryFromDb.setCategoryName(category.getCategoryName());
       Category updatedCategory = categoryRepository.save(findCategoryFromDb);
       return modelMapper.map(updatedCategory, CategoryDTO.class);
    }
}