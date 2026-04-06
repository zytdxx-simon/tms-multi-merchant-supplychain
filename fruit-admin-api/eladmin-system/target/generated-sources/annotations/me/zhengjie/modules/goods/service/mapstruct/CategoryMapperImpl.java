package me.zhengjie.modules.goods.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.goods.domain.Category;
import me.zhengjie.modules.goods.service.dto.CategoryDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class CategoryMapperImpl implements CategoryMapper {

    @Override
    public Category toEntity(CategoryDto dto) {
        if ( dto == null ) {
            return null;
        }

        Category category = new Category();

        category.setCategoryId( dto.getCategoryId() );
        category.setName( dto.getName() );
        category.setDescription( dto.getDescription() );
        category.setParentId( dto.getParentId() );
        category.setType( dto.getType() );
        category.setWeight( dto.getWeight() );
        category.setStatus( dto.getStatus() );
        category.setCreateTime( dto.getCreateTime() );
        category.setUpdateTime( dto.getUpdateTime() );
        category.setCatpic( dto.getCatpic() );

        return category;
    }

    @Override
    public CategoryDto toDto(Category entity) {
        if ( entity == null ) {
            return null;
        }

        CategoryDto categoryDto = new CategoryDto();

        categoryDto.setCategoryId( entity.getCategoryId() );
        categoryDto.setName( entity.getName() );
        categoryDto.setDescription( entity.getDescription() );
        categoryDto.setParentId( entity.getParentId() );
        categoryDto.setType( entity.getType() );
        categoryDto.setWeight( entity.getWeight() );
        categoryDto.setStatus( entity.getStatus() );
        categoryDto.setCatpic( entity.getCatpic() );
        categoryDto.setCreateTime( entity.getCreateTime() );
        categoryDto.setUpdateTime( entity.getUpdateTime() );

        return categoryDto;
    }

    @Override
    public List<Category> toEntity(List<CategoryDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<Category> list = new ArrayList<Category>( dtoList.size() );
        for ( CategoryDto categoryDto : dtoList ) {
            list.add( toEntity( categoryDto ) );
        }

        return list;
    }

    @Override
    public List<CategoryDto> toDto(List<Category> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<CategoryDto> list = new ArrayList<CategoryDto>( entityList.size() );
        for ( Category category : entityList ) {
            list.add( toDto( category ) );
        }

        return list;
    }
}
