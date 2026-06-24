package org.example.emarketplace.dto;

import org.springframework.web.multipart.MultipartFile;

public class ItemFormDto {
    private String name;
    private Double price;
    private String description;
    private MultipartFile photo;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public MultipartFile getPhoto() { return photo; }
    public void setPhoto(MultipartFile photo) { this.photo = photo; }
}