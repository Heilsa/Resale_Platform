package com.skypro.mapper;

import com.skypro.dto.ad.AdDTO;
import com.skypro.dto.ad.AdDetailsDTO;
import com.skypro.dto.ad.CreateAdDTO;
import com.skypro.dto.ad.UpdateAdDTO;
import com.skypro.model.Ad;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AdMapper {

    @Mapping(target = "imageUrl", source = "imageUrl")
    AdDTO toDto(Ad ad);

    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    @Mapping(target = "authorLastName", source = "author.lastName")
    @Mapping(target = "authorEmail", source = "author.email")
    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "commentsCount", expression = "java(ad.getComments() != null ? ad.getComments().size() : 0)")
    AdDetailsDTO toDetailsDto(Ad ad);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    Ad toEntity(CreateAdDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    void updateAdFromDto(UpdateAdDTO dto, @MappingTarget Ad ad);
}