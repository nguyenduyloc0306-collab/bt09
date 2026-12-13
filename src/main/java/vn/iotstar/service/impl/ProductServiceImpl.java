package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;
import vn.iotstar.mapper.ProductMapper;
import vn.iotstar.repository.*;
import vn.iotstar.service.*;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductMapper mapper;
    private final CloudinaryService cloudinaryService;

    @Override @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "id"));
        return productRepository.search(keyword == null ? "" : keyword, pageable).map(mapper::toDTO);
    }

    @Override @Transactional(readOnly = true)
    public ProductDTO findById(Long id) { return mapper.toDTO(get(id)); }

    @Override
    public ProductDTO create(ProductDTO dto, MultipartFile image) {
        Product product = mapper.toEntity(dto);
        product.setUser(userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại")));
        if (image != null && !image.isEmpty()) product.setImageUrl(upload(image));
        return mapper.toDTO(productRepository.save(product));
    }

    @Override
    public ProductDTO update(Long id, ProductDTO dto, MultipartFile image) {
        Product product = get(id);
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        if (image != null && !image.isEmpty()) {
            String old = product.getImageUrl();
            product.setImageUrl(upload(image));   // upload ảnh mới xong mới xóa ảnh cũ
            deleteImage(old);
        }
        return mapper.toDTO(productRepository.save(product));
    }

    @Override
    public void delete(Long id) {
        Product product = get(id);
        deleteImage(product.getImageUrl());
        productRepository.delete(product);
    }

    @Override @Transactional(readOnly = true)
    public long countProducts() { return productRepository.count(); }

    @Override @Transactional(readOnly = true)
    public long countByUser(Long userId) { return productRepository.countByUserId(userId); }

    private Product get(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product không tồn tại"));
    }

    private String upload(MultipartFile image) {
        CloudinaryUploadResult r = cloudinaryService.upload(image);
        return r.url() + "|" + r.publicId();
    }

    private void deleteImage(String value) {
        if (value != null && value.contains("|"))
            cloudinaryService.delete(value.substring(value.indexOf('|') + 1));
    }
}
