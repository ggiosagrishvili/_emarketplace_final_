package org.example.emarketplace.service;

import org.example.emarketplace.dto.ItemFormDto;
import org.example.emarketplace.model.Item;
import org.example.emarketplace.model.User;
import org.example.emarketplace.repository.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public Page<Item> getItemsPage(int page, String sortBy) {
        Sort sort;
        switch (sortBy) {
            case "dateAsc":
                sort = Sort.by("submissionTime").ascending();
                break;
            case "priceAsc":
                sort = Sort.by("price").ascending();
                break;
            case "priceDesc":
                sort = Sort.by("price").descending();
                break;
            case "dateDesc":
            default:
                sort = Sort.by("submissionTime").descending();
                break;
        }
        return itemRepository.findAll(PageRequest.of(page, 6, sort));
    }

    public Item getItemById(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
    }

    public void saveItem(ItemFormDto dto, User currentUser) throws IOException {
        String photoUrl = "https://images.unsplash.com/photo-1531403009284-440f080d1e12?ixlib=rb-1.2.1&auto=format&fit=crop&w=600&q=80"; // ლამაზი Default ფოტო

        if (dto.getPhoto() != null && !dto.getPhoto().isEmpty()) {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String uniqueFileName = UUID.randomUUID().toString() + "_" + dto.getPhoto().getOriginalFilename();
            Path filePath = uploadPath.resolve(uniqueFileName);
            Files.copy(dto.getPhoto().getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            photoUrl = "/uploads/" + uniqueFileName;
        }

        Item item = new Item(
                dto.getName(),
                dto.getPrice(),
                dto.getDescription(),
                LocalDateTime.now(),
                photoUrl,
                currentUser
        );

        itemRepository.save(item);
    }
}