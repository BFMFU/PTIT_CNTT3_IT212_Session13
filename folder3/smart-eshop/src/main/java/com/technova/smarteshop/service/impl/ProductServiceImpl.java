package com.technova.smarteshop.service.impl;

import com.technova.smarteshop.constant.AppConstants;
import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.product.CreateProductRequest;
import com.technova.smarteshop.dto.product.ProductResponse;
import com.technova.smarteshop.dto.product.UpdateProductRequest;
import com.technova.smarteshop.entity.Category;
import com.technova.smarteshop.entity.Product;
import com.technova.smarteshop.entity.enums.ActiveStatus;
import com.technova.smarteshop.exception.BadRequestException;
import com.technova.smarteshop.exception.ResourceNotFoundException;
import com.technova.smarteshop.mapper.ProductMapper;
import com.technova.smarteshop.repository.CategoryRepository;
import com.technova.smarteshop.repository.ProductRepository;
import com.technova.smarteshop.service.ProductService;
import com.technova.smarteshop.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * Implementation của {@link ProductService}.
 *
 * <p><b>N+1 Prevention:</b> Tất cả query trả về sản phẩm đều dùng @EntityGraph
 * hoặc JOIN FETCH để load category cùng 1 SQL query. MapStruct mapper
 * sẽ truy cập product.getCategory().getName() - nếu không JOIN FETCH sẽ N+1.
 *
 * @author TechNova Development Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Value("${app.inventory.low-stock-threshold:5}")
    private int lowStockThreshold;

    /**
     * {@inheritDoc}
     *
     * <p><b>Giải thích sortBy:</b>
     * <ul>
     *   <li>"price_asc": Giá tăng dần</li>
     *   <li>"price_desc": Giá giảm dần</li>
     *   <li>"newest": Mới nhất (theo createdAt)</li>
     * </ul>
     */
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getActiveProducts(
        String keyword, String categorySlug,
        BigDecimal minPrice, BigDecimal maxPrice,
        String sortBy, int page, int size
    ) {
        // Xác định Sort order từ sortBy parameter
        Sort sort = resolveSortOrder(sortBy);
        // Convert page từ 1-indexed (UI) sang 0-indexed (Spring Data)
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size, sort);

        // Dùng Specification để build query động
        var spec = com.technova.smarteshop.util.ProductSpecification
            .buildActiveProductSpec(keyword, categorySlug, minPrice, maxPrice);

        Page<Product> productPage = productRepository.findAll(spec, pageable);

        // ⚠️ N+1 đã giải quyết bởi Specification join fetch category trong query
        Page<ProductResponse> responsePage = productPage.map(productMapper::toResponse);
        return PagedResponse.from(responsePage);
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>⚠️ N+1 đã giải quyết:</b> findBySlugAndStatus dùng @EntityGraph("category")
     * nên category được load trong cùng SQL query.
     */
    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlugAndStatus(slug, ActiveStatus.ACTIVE)
            .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm", "slug", slug));

        return productMapper.toResponse(product);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getAllProductsForAdmin(
        String status, String keyword, int page, int size
    ) {
        ActiveStatus activeStatus = null;
        if (StringUtils.hasText(status)) {
            try {
                activeStatus = ActiveStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Trạng thái không hợp lệ: " + status);
            }
        }

        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size,
            Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Product> productPage = productRepository.findAllForAdmin(
            activeStatus,
            StringUtils.hasText(keyword) ? keyword : null,
            pageable
        );

        return PagedResponse.from(productPage.map(productMapper::toResponse));
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>Quy trình:</b>
     * <ol>
     *   <li>Kiểm tra Category tồn tại</li>
     *   <li>Tự động tạo slug nếu không cung cấp</li>
     *   <li>Kiểm tra slug chưa trùng lặp</li>
     *   <li>Lưu sản phẩm mới</li>
     * </ol>
     */
    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        // Bước 1: Kiểm tra Category tồn tại
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Danh mục", "id", request.getCategoryId()));

        // Bước 2: Tạo hoặc validate slug
        String slug = StringUtils.hasText(request.getSlug())
            ? request.getSlug().trim().toLowerCase()
            : SlugUtil.generateSlug(request.getName());

        // Bước 3: Kiểm tra slug chưa tồn tại
        if (productRepository.existsBySlug(slug)) {
            throw new BadRequestException("Slug '" + slug + "' đã tồn tại. Vui lòng chọn slug khác");
        }

        // Bước 4: Tạo sản phẩm mới
        Product product = Product.builder()
            .category(category)
            .name(request.getName().trim())
            .slug(slug)
            .brand(request.getBrand().trim())
            .price(request.getPrice())
            .stockQuantity(request.getStockQuantity())
            .imageUrl(request.getImageUrl())
            .attributes(request.getAttributes())
            .description(request.getDescription())
            .status(ActiveStatus.ACTIVE)
            .build();

        Product saved = productRepository.save(product);
        log.info("Tạo sản phẩm mới thành công: id={}, name={}", saved.getId(), saved.getName());

        return productMapper.toResponse(saved);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Chỉ cập nhật các field không null trong request (PATCH-style).
     */
    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, UpdateProductRequest request) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm", "id", productId));

        // Cập nhật từng field nếu được cung cấp (null = không thay đổi)
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Danh mục", "id", request.getCategoryId()));
            product.setCategory(category);
        }
        if (StringUtils.hasText(request.getName())) {
            product.setName(request.getName().trim());
        }
        if (StringUtils.hasText(request.getBrand())) {
            product.setBrand(request.getBrand().trim());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }
        if (StringUtils.hasText(request.getImageUrl())) {
            product.setImageUrl(request.getImageUrl());
        }
        if (request.getAttributes() != null) {
            product.setAttributes(request.getAttributes());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }

        Product updated = productRepository.save(product);
        log.info("Cập nhật sản phẩm thành công: id={}", productId);

        return productMapper.toResponse(updated);
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>Soft Delete:</b> Đặt status = INACTIVE thay vì xóa thật.
     * Đảm bảo toàn vẹn dữ liệu lịch sử đơn hàng.
     */
    @Override
    @Transactional
    public void softDeleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm", "id", productId));

        product.setStatus(ActiveStatus.INACTIVE);
        productRepository.save(product);
        log.info("Soft delete sản phẩm thành công: id={}", productId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getLowStockProducts(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size,
            Sort.by(Sort.Direction.ASC, "stockQuantity"));

        Page<Product> productPage = productRepository.findLowStockProducts(
            lowStockThreshold, ActiveStatus.ACTIVE, pageable
        );

        return PagedResponse.from(productPage.map(productMapper::toResponse));
    }

    // ===== PRIVATE HELPERS =====

    /**
     * Chuyển sortBy string thành Spring Data Sort object.
     *
     * @param sortBy tên sort option
     * @return Sort object
     */
    private Sort resolveSortOrder(String sortBy) {
        if (!StringUtils.hasText(sortBy)) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sortBy.toLowerCase()) {
            case AppConstants.SORT_PRICE_ASC  -> Sort.by(Sort.Direction.ASC, "price");
            case AppConstants.SORT_PRICE_DESC -> Sort.by(Sort.Direction.DESC, "price");
            case AppConstants.SORT_NEWEST     -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }
}
